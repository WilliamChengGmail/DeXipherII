/********************************************************************
*
* Revision History:
*	2015/09/02: Version 0.1 0.1 release.
*	2015/10/01: Version 1.0 0.0 release. 
*	2015/10/10: Version 1.0 0.1 Modify picode detection parameters. 
*	2015/10/23: Version 1.0 0.2 Fix picode 聚集時被全部濾除的 bug.
*	2015/11/24: Version 1.0 0.3 picode 正反面判斷合併角度輸出，(eg. 35 degree :(正面，angle = 35), -35 degree: (反面, angle = 35)
*	2015/12/22: Version 1.0.0.4 release.
				[Modify]修改檢測流程以及改善 Recognition 以及 Detection 的效能
				[Modify]開放參數，可同時供 BMB1 BMB2 測試
*	2015/12/30: Version 1.0.0.5 release.
				[Modify]加大檢測 Buf 的量至 2048 個/image
				[Add]	防止超出預設 Beads 最大量判斷機制，避免記憶體存取違規
*	2016/01/04: Version 1.0.0.6 release.
				[Modify]減少記憶體宣告
				[Modify]將 eBetterId 功能整併到 eFastId，eBetterId 功能取消
*	2016/01/05: Version 1.0.0.7 release.
				[Modify]修正 Initial 後 Release 再 Initial 會 Crash 問題.
*	2016/03/10: Version 1.0.0.8 release
				[Modify]eFluorescenceValue, MicroBarcodeRecog_GetFluorescenceAry, 原本是 300 多點取中間 200 點做 summary, 改為 1500 多點中間取 1000 點做
*	2016/05/05: Version 1.0.2.0 release
				[Modify]: 將 not used 的 function 拿掉
				[Modify]: MicroBarcodeRecog_Initial 拿掉不用的參數，並新增一個 modeBMB 定義目前的 SDK 是 for BMB1 還是 BMB2
				[Modify]: eFastId 拿掉 modeBMB 參數，改至 MicroBarcodeRecog_Initial 定義
				[Modify]: eAvgBackgroundValue 依據在 MicroBarcodeRecog_Initial 定義的 BMB Mode 自動調整取點位置 
				[Modify]: eFluorescenceValue  依據在 MicroBarcodeRecog_Initial 定義的 BMB Mode 自己判別需統計中間 200 個還是 1000 個位置的螢光總和
				[Modify]: MicroBarcodeRecog_GetFluorescenceAry  依據在 MicroBarcodeRecog_Initial 定義的 BMB Mode 自己判別需紀錄中間 200 個還是 1000 
						  個位置的螢光值，並輸出至參數 iFluorescenceValueArray
				[Add]	: Error Message retERR10003=-10003, //--Error: This mode is not supported.
				[Modify]: 修改內部參數	
*	2016/05/18: Version 1.0.2.1 release
				[Add]	: 新增對於外圈是否有異物的判斷	
*	2016/06/03: Version 1.0.2.2 release
				[Modify]: 修正外圈異物判斷
				[Modify]: 原點改內圈大Mark 中心點
				[Modify]: BMB1 與 BMB2 的架構分開	
*	2016/06/03: Version 1.0.2.3 release
				[Add]	: 開放是否要做二次定位的控制參數
*	2016/07/05: Version 1.0.3.0 release
				[Delete]: BMB2 的判斷流程
				[Add]	: 非同心圓的判斷以及修正
				[Modify]: 程式加速
				[Modify]: 改善光圈影響
*********************************************************************/
#ifndef BETTERID_H_
#define BETTERID_H_

#define DLLDIR   __declspec(dllexport)     // export DLL information

#define		PAD_TO_BOUNDARY     55
#define		MAX_NUM_BEAD		2048
#define		_MAX_ANGLE_SIZE		360

typedef struct
{
	long lId;				//--Recognized bead Id
	long lCx;				//--Center X coor. of bead
	long lCy;				//--Center Y coor. of bead
	long lAng;				//--In-plan rotation angle of bead
	long lSumFluorescence[4];  //--The sum of fluorescence area
} xBeadInfo_t; 

typedef struct
{
	long lSize;			/* Dir:In */ /* Size of this structure */
	long lSeq;			/* Dir:In */ /* Sequency Number. The image process software can ignore this member, and should not change this member. */
	void *pvImg;		/* Dir:In */ /* */ 
	long lImgSzX;		/* Dir:In */ /* */ 
	long lImgSzY;		/* Dir:In */ /* */ 
	long lImgSzDepth;	/* Dir:In */ /* 8=8bit Mono ; 12=12bit Mono */ 
	long lEnhance;		/* Dir:In */ /* 0= do not enhance image before processing image ; 1=enhance image before processing image */ 
	long lNumOfBeads;	/* Dir:Out */ /* The total number of beads been ID */
	float fAvgBackgroundValue;
	long plReserve[PAD_TO_BOUNDARY];
	xBeadInfo_t pxBeadAry[MAX_NUM_BEAD] ;  /* Dir:Out */ /* Currently the CCD we use is 1.4M, and each bead is 27*73=1971 pixels. So in one picture, the max number of beads is 698 */
} xImgProcessInfo_t;

typedef enum
{
	retOK=0,	//--OK

	//--MicroBarcodeRecog_Initial//////////////////////////////////////////////////////////////////////////
	retERR10001=-10001,	//--Error: This image size is not supported.
	retERR10003=-10003, //--Error: This mode is not supported.

	//--MicroBarcodeRecog_Release//////////////////////////////////////////////////////////////////////////
	retERR10002=-10002,	//--Error: This image size is not supported.

	//--MicroBarcodeRecog_DecideWellType///////////////////////////////////////////////////////////////////
	//Input Error
	retERR10100=-10100,	//--Error: BetterId SDK initialization is fail.
	retERR10101=-10101,	//--Error: This image size is not supported.
	retERR10102=-10102,	//--Error: The structure size is error.
	retERR10103=-10103,	//--Error: This image depth is not supported.
	retERR10104=-10104,	//--Error: The input image buffer is invalid.

	//Memory Error
	retERR10111=-10111,	//--Error: Internal memory 1 of BetterId SDK is invalid.
	retERR10112=-10112,	//--Error: Internal memory 2 of BetterId SDK is invalid.
	retERR10113=-10113,	//--Error: Internal memory 3 of BetterId SDK is invalid.


	//--MicroBarcodeRecog_DecideBeadType///////////////////////////////////////////////////////////////////
	retERR10200=-10200,	//--Error: BetterId SDK initialization is fail.
	retERR10201=-10201,	//--Error: This image size is not supported.
	retERR10202=-10202,	//--Error: The structure size is error.
	retERR10203=-10203,	//--Error: This image depth is not supported.
	retERR10204=-10204,	//--Error: The input image buffer is invalid.

	//Memory Error
	retERR10211=-10211,	//--Error: Internal memory 1 of BetterId SDK is invalid.
	retERR10212=-10212,	//--Error: Internal memory 2 of BetterId SDK is invalid.
	retERR10213=-10213,	//--Error: Internal memory 3 of BetterId SDK is invalid.
	retERR10214=-10214,	//--Error: Internal memory 4 of BetterId SDK is invalid.

	//--MicroBarcodeRecog_SetBeadType//////////////////////////////////////////////////////////////////////
	retERR10300=-10300,	//--Error: BetterId SDK initialization is fail.
	retERR10301=-10301,	//--Error: The input type of bead must is 0 or 1.

	//--eFastId////////////////////////////////////////////////////////////////////////////////////////////
	retERR11000=-11000,	//--Error: BetterId SDK initialization is fail.
	retERR11001=-11001,	//--Error: This image size is not supported.
	retERR11002=-11002,	//--Error: The structure size is error.
	retERR11003=-11003,	//--Error: This image depth is not supported.
	retERR11004=-11004,	//--Error: The input image buffer is invalid.

	//Memory Error
	retERR11101=-11101,	//--Error: Internal memory 1 of BetterId SDK is invalid.
	retERR11102=-11102,	//--Error: Internal memory 2 of BetterId SDK is invalid.
	retERR11103=-11103,	//--Error: Internal memory 3 of BetterId SDK is invalid.
	retERR11104=-11104,	//--Error: Internal memory 4 of BetterId SDK is invalid.

	//--eBetterId ////////////////////////////////////////////////////////////////////////////////////////
	//Input Error
	retERR12000=-12000,	//--Error: BetterId SDK initialization is fail.
	retERR12001=-12001,	//--Error: This image size is not supported.
	retERR12002=-12002,	//--Error: The structure size is error.
	retERR12003=-12003,	//--Error: This image depth is not supported.
	retERR12004=-12004,	//--Error: The input image buffer is invalid.


	//--eFluorescenceValue ///////////////////////////////////////////////////////////////////////////////
	//Input Error
	retERR13000=-13000,	//--Error: BetterId SDK initialization is fail.
	retERR13001=-13001,	//--Error: This image size is not supported.
	retERR13002=-13002,	//--Error: The structure size is error.
	retERR13003=-13003,	//--Error: This image depth is not supported.
	retERR13004=-13004,	//--Error: The input image buffer is invalid.
	retERR13005=-13005,	//--Error: The index of fluorescence buffer is invalid.


	//--eAvgBackgroundValue //////////////////////////////////////////////////////////////////////////////
	//Input Error
	retERR14000=-14000,	//--Error: BetterId SDK initialization is fail.
	retERR14001=-14001,	//--Error: This image size is not supported.
	retERR14002=-14002,	//--Error: The structure size is error.
	retERR14003=-14003,	//--Error: This image depth is not supported.
	retERR14004=-14004,	//--Error: The input image buffer is invalid.

	//Memory Error
	retERR14101=-14101,	//--Error: Internal memory 1 of BetterId SDK is invalid.
	retERR14102=-14102,	//--Error: Internal memory 2 of BetterId SDK is invalid.
	retERR14103=-14103,	//--Error: Internal memory 3 of BetterId SDK is invalid.

	//Output Error
	retERR14900=-14900	//--Error: The number of pixel for calculating average background value is not enough

}eRetCode_t;

#ifdef    __cplusplus
extern "C" {
#endif    /*    __cplusplus    */

	//////////////////////////////////////////////////////////////////////////
	// [parameter]	lWidth			: image width
	// [parameter]	lHeight			: image height
	eRetCode_t DLLDIR MicroBarcodeRecog_Initial			(int lWidth, int lHeight);

	//////////////////////////////////////////////////////////////////////////
	eRetCode_t DLLDIR MicroBarcodeRecog_Release			();

	//////////////////////////////////////////////////////////////////////////
	// [parameter]	isCountMode		: [0]-> 檢測模式, [1]-> 計數模式
	// [parameter]	isCheckFloArea	: [0]-> 忽略中間螢光區域瑕疵. [1]->檢測中間螢光區域瑕疵
	// [parameter]	isFineDet		: [0]-> 不使用二次定位. [1]->使用二次定位
	// [parameter]	detRadius		: [BMB1]->27, 可調整此參數因應
	// [parameter]	detRadiusRatio	: [BMB1]-> 建議值為 0.9 - 0.95
	eRetCode_t DLLDIR eFastId							(xImgProcessInfo_t *xImgInfo, unsigned char isCountMode, unsigned char isCheckFloArea, unsigned char isFineDet, int detRadius, float detRadiusRatio);

	//////////////////////////////////////////////////////////////////////////
	eRetCode_t DLLDIR eFluorescenceValue				(xImgProcessInfo_t *xImgInfo,int llIndex);

	//////////////////////////////////////////////////////////////////////////
	eRetCode_t DLLDIR eAvgBackgroundValue				(xImgProcessInfo_t *xImgInfo, void *pvFluoImg, int imgDepth, float *fAvgFluoBkValue);

	//////////////////////////////////////////////////////////////////////////
	// get 200 fluorescence data
	eRetCode_t DLLDIR MicroBarcodeRecog_GetFluorescenceAry(xImgProcessInfo_t *xImgInfo,int iBeadNo, int *iFluorescenceValueArray);
	
#ifdef    __cplusplus
}
#endif    /*    __cplusplus    */

#endif //BETTERID_H_
