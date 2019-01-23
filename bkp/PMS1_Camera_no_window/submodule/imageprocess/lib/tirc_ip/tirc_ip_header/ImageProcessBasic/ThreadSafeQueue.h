#ifndef __THREADSAFE_QUEUE_H_
#define __THREADSAFE_QUEUE_H_
#include <windows.h>
#include <stdlib.h>
#include <stdio.h>
#include <queue>

template < typename T >
class ThreadSafeQueue {
public:
	ThreadSafeQueue();
	~ThreadSafeQueue();
	void push(T& item);
	T pop();
	int size();
private:
	std::queue<T> m_queue;
	CRITICAL_SECTION   bufferLock;
};

template < typename T >
ThreadSafeQueue<T>::ThreadSafeQueue()
{
	InitializeCriticalSection(&bufferLock);
}

template < typename T >
int ThreadSafeQueue<T>::size()
{
	int queue_size;
	EnterCriticalSection(&bufferLock);
	queue_size = m_queue.size();
	LeaveCriticalSection(&bufferLock);
	return queue_size;
}

template < typename T >
ThreadSafeQueue<T>::~ThreadSafeQueue()
{
	DeleteCriticalSection(&bufferLock);
}

template < typename T >
void ThreadSafeQueue<T>::push(T& item)
{
	EnterCriticalSection (&bufferLock);
	m_queue.push(item);
	LeaveCriticalSection (&bufferLock);
}

template < typename T >
T ThreadSafeQueue<T>::pop()
{
	EnterCriticalSection (&bufferLock);
	T item = m_queue.front();
	m_queue.pop();	
	LeaveCriticalSection (&bufferLock);
	return item;
}
#endif //__THREADSAFE_QUEUE_H_


