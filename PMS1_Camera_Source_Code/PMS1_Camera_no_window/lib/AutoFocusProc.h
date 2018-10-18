/********************************************************************
*
* Copyright (c) 2011 Visionatics Inc. 
*
* You can use this this in any way you want,
* BUT LEAVE THIS HEADER INTACT.
*
* Company:	Visionatics Inc.
* Tel:		886-6-2369843				
* Fax:		886-6-2369843
* E-Mail: 	sales@visionatics.com.tw		
* Web:		http://www.visionatics.com.tw

* Revision History:
*	2013/02/07: Release Version 1.0.	
*	2013/03/26: Release Version 1.1. Fix the sdk bug (if user always input the same images, and returns the unclear image).
*	2013/05/03: Release Version 1.2. Add Parameter (iMotorMinMoveStep) for controlling the minimum moving step of Z axis.
*	2013/05/15: Release Version 1.3. Fix Bug for 12 bits image buffer format.
*
*********************************************************************/

#define DLLDIR   __declspec(dllexport)     // export DLL information

typedef enum
{
	retOK = 0,					//--OK

	//--AutoFocusProc_Initial//////////////////////////////////////////////////////////////////////////
	//Input Error
	retERR30001 = -30001,		//--Error: The input image size is not supported.
	retERR30002 = -30002,		//--Error: The input image depth is not supported.
	retERR30003 = -30003,		//--Error: The parameter ¡§iMotorZBasePos¡¨ is not supported.
	retERR30004 = -30004,		//--Error: The parameter ¡§iRelativeStartPos¡¨ is not supported.
	retERR30005 = -30005,		//--Error: The parameter ¡§iRelativeEndPos¡¨ is not supported.
	retERR30006 = -30006,		//--Error: The parameter ¡§iRelativeStartPos¡¨ and "iRelativeEndPos" are the same.
	retERR30007 = -30007,		//--Error: The search range is over the search threshold.

	//--AutoFocusProc_Release//////////////////////////////////////////////////////////////////////////
	//Memory Error
	retERR30101 = -30101,		//--Error: AutoFocusProc SDK has not been initialized.

	//--AutoFocusProc_SetInputImage///////////////////////////////////////////////////////////////////////
	//Input Error
	retERR30200 = -30200,		//--Error: AutoFocusProc SDK has not been initialized.
	retERR30201	= -30201,		//--Error: The parameter ¡§iCurMotorZPos¡¨ is not supported.
	//Memory Error
	retERR30202 = -30202,		//--Error: The input image buffer is invalid.

	//--AutoFocusProc_GetNextMotorZPos////////////////////////////////////////////////////////////////////
	//Input Error
	retERR30300 = -30300,		//--Error: AutoFocusProc SDK has not been initialized.
	//Memory Error
	retERR30301 = -30301,		//--Error: The next motor z-position is out of range.

	//--AutoFocusProc_GetFocusStatus////////////////////////////////////////////////////////////////////
	//Input Error
	retERR30400 = -30400,		//--Error: AutoFocusProc SDK has not been initialized
	retERR30401 = -30401,		//--Error: The focus motor z-position is out of range

	//--GetSharpnessValue/////////////////////////////////////////////////////////////////////////////////
	//Input Error
	retERR30500 = -30500,		//--Error: The input image size is not supported.
	retERR30501 = -30501,		//--Error: The input image depth is not supported.
	//Memory Error
	retERR30502 = -30502,		//--Error: The input image buffer is invalid.

}eRetCode_t;



#ifdef    __cplusplus
extern "C" {
#endif    /*    __cplusplus    */


eRetCode_t	DLLDIR	AutoFocusProc_Initial(int iImgWidth, int iImgHeight, int iImgBits, int iMotorZBasePos, int iRelativeStartPos, int iRelativeEndPos,int iMotorMinMoveStep);
eRetCode_t	DLLDIR	AutoFocusProc_Release();

eRetCode_t	DLLDIR	AutoFocusProc_SetInputImage(unsigned char *pucImgBuf, int iCurMotorZPos, int *iAFProcStatus);
eRetCode_t	DLLDIR	AutoFocusProc_GetNextMotorZPos(int *iNextMotorZPos);
eRetCode_t	DLLDIR	AutoFocusProc_GetFocusStatus(int *iFocusStatus, int *iFocusMotorZPos);

eRetCode_t	DLLDIR	AutoFocusProc_GetTotalProcessImgNum(int *iTotalProcessImgNum);

eRetCode_t	DLLDIR	GetSharpnessValue(unsigned char *pucImgBuf, int iImgWidth, int iImgHeight, int iImgBits, float *fSharpnessVal);


#ifdef    __cplusplus
}
#endif    /*    __cplusplus    */


