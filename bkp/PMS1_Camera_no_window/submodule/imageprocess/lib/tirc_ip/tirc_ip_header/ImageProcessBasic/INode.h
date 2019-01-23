#ifndef __INODE_H_
#define __INODE_H_

#include <Windows.h>

class INode{
protected:
	std::string m_class_name;
	INode* m_next = NULL; // next node
	INode* m_previous = NULL; // previous node
	
public:
	virtual void setNextAndRememberAsPrevious(INode* next){
		setNext( next );
		if (next != NULL){
			next->setPrevious(this);
		}
	}

	virtual void setNext(INode* next){ 
		m_next = next;
		onSetNext(next);
	}

	virtual void setPrevious(INode* previous){ m_previous = previous; }
	virtual INode* getPrevious(){ return m_previous; };
	virtual INode* getNext(){ return m_next; }
	virtual std::string& getName(){ return m_class_name; };	
	
	virtual void onSetNext(INode* next){};
};

#endif //__INODE_H_