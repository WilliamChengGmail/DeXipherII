#ifndef __BLOCK_QUEUE_H_
#define __BLOCK_QUEUE_H_
#include <windows.h>
#include <stdlib.h>
#include <stdio.h>
#include <queue>

#define DELAY_START_BY_CALL -1

template < typename T >
class BlockQueue {
public:
	BlockQueue() : BlockQueue(1000){}
	BlockQueue(int max_size);
	void setDelayConsume(int num);
	int getDelayNum();
	void startPop();
	bool isStartByCall();
	~BlockQueue();
	void push(T& item);
	T pop();
	int size();
	void releaseAllCV();	
private:
	int m_max_size;
	std::queue<T> m_queue;
	bool bExit;
	bool bDelayConsume;
	bool bStartByCall;
	size_t delayNum;

	CONDITION_VARIABLE bufferNotEmpty;
	CONDITION_VARIABLE bufferNotFull;
	CRITICAL_SECTION   bufferLock;
};

template < typename T >
bool BlockQueue<T>::isStartByCall()
{
	return bStartByCall;
}

template < typename T >
int BlockQueue<T>::getDelayNum()
{
	return delayNum;
}

template < typename T >
void BlockQueue<T>::setDelayConsume(int num)
{
	bStartByCall = false;
	if (0 == num || num < DELAY_START_BY_CALL){
		delayNum = 0;
		bDelayConsume = false;
	} else {
		bDelayConsume = true;
		if (num == DELAY_START_BY_CALL){
			delayNum = max(m_max_size - 10, 1); //要delay的話至少大於1					
			bStartByCall = true;
		} else {
			delayNum = num;
		}
	}
}

template < typename T >
BlockQueue<T>::BlockQueue(int max_size)
{
	bExit = false;
	m_max_size = max_size;
	InitializeConditionVariable(&bufferNotEmpty);
	InitializeConditionVariable(&bufferNotFull);

	InitializeCriticalSection(&bufferLock);

	bDelayConsume = false;
	bStartByCall = false;
	delayNum = 0;
}

template < typename T >
void BlockQueue<T>::releaseAllCV()
{
	bExit = true;
	WakeAllConditionVariable(&bufferNotFull);
	WakeAllConditionVariable(&bufferNotEmpty);
}

template < typename T>
void BlockQueue<T>::startPop(){
	WakeConditionVariable(&bufferNotEmpty);
}

template < typename T >
int BlockQueue<T>::size()
{
	int queue_size;
	EnterCriticalSection(&bufferLock);
	queue_size = m_queue.size();
	LeaveCriticalSection(&bufferLock);
	return queue_size;
}

template < typename T >
BlockQueue<T>::~BlockQueue()
{
	releaseAllCV();
	DeleteCriticalSection(&bufferLock);
}

template < typename T >
void BlockQueue<T>::push(T& item)
{
	EnterCriticalSection (&bufferLock);

	while (m_queue.size() == m_max_size && bExit == false){
		// Buffer is full - sleep so consumers can get items.
		SleepConditionVariableCS(&bufferNotFull, &bufferLock, INFINITE);
	}

	if (bExit){
		LeaveCriticalSection(&bufferLock);
		return;
	}


	// Insert the item at the end of the queue and increment size.
	m_queue.push(item);
	int queue_size = m_queue.size();
	LeaveCriticalSection (&bufferLock);
	//為了加速，使用延遲儲存
	if (bDelayConsume){
		if ( queue_size >= delayNum ){
			// If a consumer is waiting, wake it.
			WakeConditionVariable(&bufferNotEmpty);
		}	
	} else {
		WakeConditionVariable(&bufferNotEmpty);
	}
}

template < typename T >
T BlockQueue<T>::pop()
{
	EnterCriticalSection (&bufferLock);
	
	while (m_queue.size() == 0 && bExit == false){		
		// Buffer is empty - sleep so producers can create items.			
		SleepConditionVariableCS(&bufferNotEmpty, &bufferLock, INFINITE);		
	}

	if (bExit && m_queue.size() == 0){
		LeaveCriticalSection(&bufferLock);
		T item;
		return item;
	} 

	// Consume the first available item.
	T item = m_queue.front();
	m_queue.pop();	

	LeaveCriticalSection (&bufferLock);

	// If a producer is waiting, wake it.
	WakeConditionVariable(&bufferNotFull);
	return item;
}
#endif //__BLOCK_QUEUE_H_


