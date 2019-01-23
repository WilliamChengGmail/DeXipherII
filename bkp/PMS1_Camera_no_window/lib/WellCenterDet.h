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
*	2012/06/08: Release Version 1.0.	for ABC 1000A Machine.
*	2012/06/08: Release Version 1.1.	for Wistron Machine.
*	2012/09/04: Release Version 1.2.	for rotating image (1038*1388).
*	2012/12/11: Release Version 1.3.	Modify the parameters of curve for glass Well template.
*	2013/01/07: Release Version 1.4.	Add all functions can process the 16 bits raw data.  
*	2013/02/07: Release Version 1.5.	Modify the error code. Add the project index (Index=2).
*	2013/05/15: Release Version 1.6. 	Fix Bug for 12 bits image buffer format.
*
*********************************************************************/

#define DLLDIR   __declspec(dllexport)     // export DLL information

typedef enum
{
	retOK=0,			//--The operation is success.

	//--WellCenterDet_Initial//////////////////////////////////////////////////////////////////////////
	retERR20001=-20001,		//--Error: The image size is not supported.
	retERR20002=-20002,		//--Error: The parameter ¡§WellDiameter_Micrometer¡¨ is not supported.
	retERR20003=-20003,		//--Error: The parameter ¡§Image_MicrometerPerPiexel¡¨ is not supported.
	retERR20004=-20004,		//--Error: The parameter ¡§Motor_MicrometerPerStep¡¨ is not supported.

	//--WellCenterDet_Release//////////////////////////////////////////////////////////////////////////
	retERR20005=-20005,		//--Error: The image size is not supported.

	//--WellCenterDet_SetInitialCenterPos///////////////////////////////////////////////////////////////////
	//Input Error
	retERR20100=-20100,	//--Error: WellCenterDet SDK has not been initialized.
	retERR20101=-20101,	//--Error: The initialization of WellCenterDet SDK fails.

	//Memory Error
	retERR20111=-20111,	//--Error: Internal memory 1 of WellCenterDet SDK is invalid.
	retERR20112=-20112,	//--Error: Internal memory 2 of WellCenterDet SDK is invalid.
	retERR20113=-20113,	//--Error: Internal memory 3 of WellCenterDet SDK is invalid.

	//--WellCenterDet_SetSequenceInput///////////////////////////////////////////////////////////////////
	//Input Error
	retERR20200=-20200,	//--Error: WellCenterDet SDK has not been initialized.
	retERR20201=-20201,	//--Error: The initialization of WellCenterDet SDK fails.
	retERR20202=-20202,	//--Error: The Motor Center Position is not set yet.
	retERR20203=-20203,	//--Error: The input number of image sequence is invalid.
	retERR20204=-20204,	//--Error: The input image buffer is invalid.

	//Memory Error
	retERR20211=-20211,	//--Error: Internal memory 1 of WellCenterDet SDK is invalid.
	retERR20212=-20212,	//--Error: Internal memory 2 of WellCenterDet SDK is invalid.
	retERR20213=-20213,	//--Error: Internal memory 3 of WellCenterDet SDK is invalid.

	//--WellCenterDet_OutputWellCenterOffset///////////////////////////////////////////////////////////////////
	//Input Error
	retERR20300=-20300,	//--Error: WellCenterDet SDK has not been initialized.
	retERR20301=-20301,	//--Error: The initialization of WellCenterDet SDK fails.
	retERR20302=-20202,	//--Error: The Motor Center Position is not set yet.
	retERR20303=-20303,	//--Error: The point of reference of input parameter is invalid.
	retERR20304=-20304,	//--Error: The well center is not detected.

	//Memory Error
	retERR20311=-20311,	//--Error: Internal memory 1 of WellCenterDet SDK is invalid.
	retERR20312=-20312,	//--Error: Internal memory 2 of WellCenterDet SDK is invalid.
	retERR20313=-20313,	//--Error: Internal memory 3 of WellCenterDet SDK is invalid.

}eRetCode_t;


#ifdef    __cplusplus
extern "C" {
#endif    /*    __cplusplus    */


	eRetCode_t DLLDIR WellCenterDet_Initial					(int iImgWidth,int iImgHeight,int iImgBit,int iWellDiameter_Micrometer,float fImage_MicrometerPerPixel,float fMotor_MicrometerPerStep);
	eRetCode_t DLLDIR WellCenterDet_Release					();

	eRetCode_t DLLDIR WellCenterDet_SetInitialCenterPos		(int iCenterMotorPosX,int iCenterMotorPosY);
	eRetCode_t DLLDIR WellCenterDet_SetSequenceInput		(unsigned char *pucImgBuf,int iSequenceNum,int iCurMotorPosX,int iCurMotorPosY);
	eRetCode_t DLLDIR WellCenterDet_OutputWellCenterOffset	(float *iCenterMotorOffsetX,float *iCenterMotorOffsetY);

	
#ifdef    __cplusplus
}
#endif    /*    __cplusplus    */


