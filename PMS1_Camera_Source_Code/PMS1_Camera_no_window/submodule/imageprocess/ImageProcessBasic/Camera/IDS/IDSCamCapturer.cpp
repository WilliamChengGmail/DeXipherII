#include "IDSCamCapturer.h"
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>

#include "CommandBuilder.h"

using namespace cv;

#define PREVIEW_WINDOW_TITLE "Preview"

IDSCamCapturer* IDSCamCapturer::instance = NULL;

IDSCamCapturer::IDSCamCapturer()
{
	instance = this;
	m_class_name = "DISCamCapturer";
	LOG_TRACE(m_class_name, "Constructor");
	InitializeCriticalSection(&m_lock);
	//註冊接受power manage機制
	WindowPowerMonitor* windowPowerMonitor = WindowPowerMonitor::getInstance();
	windowPowerMonitor->registerPowerEventListener(this);
	//起始命令接受機制
	DWORD dwThreadID;
	m_cmd_thread = CreateThread(
		NULL,              // default security
		0,                 // default stack size
		(LPTHREAD_START_ROUTINE)this->disCamCmdThreadFunc,        // name of the thread function
		(LPVOID)this,              // no thread parameters
		0,                 // default startup flags
		&dwThreadID);
	//end of 起始命令接受機制

	m_nDispModeSel = e_disp_mode_bitmap;
	m_output_channel = Binary;

	//init dis camera
	pushCmd(init);

	//timeCounter.addLimit(0, 1, 0);
	//timeCounter.add();
}

IDSCamCapturer::~IDSCamCapturer()
{
	pushCmd(close_camera);
	pushCmd(end_procedure);
	WaitForSingleObject(m_cmd_thread, INFINITE);
	CloseHandle(m_cmd_thread);
	DeleteCriticalSection(&m_lock);
	instance = NULL;
	LOG_TRACE(m_class_name, "Destroyed");
}

void IDSCamCapturer::pushCmd(capture_cmd cmd){
	m_cmd_queue.push(CommandBuilder::buildSingle(cmd));
}

void IDSCamCapturer::inquireGain(int gain_type, int gain_value){
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, inquire_gain, gain_type, gain_value);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::setGainFactor(int gain_type, int gain_value){
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, set_gain_factor, gain_type, gain_value);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::setExposure(double value){
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, set_exposure, value);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::setImageSize(int w, int h){
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, set_image_size, w, h);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::startCapture(int captureNumber){
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, start_capture, captureNumber);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::setAutoFocusArea(int x, int y, int w, int h){
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, set_auto_focus_area, x, y, w, h);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::setFocus(UINT distance){
	
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, set_manual_focus_distance, distance);
	m_cmd_queue.push(command);

	b_setFocus = false;
	while (!isSetFocusDone()){ // Block function
		Sleep(10);
	}
	if (m_isPreview /*|| m_delay_focus_counter > 0*/){
		Sleep(20); //在Preview的時候好像會太快讀取，睡一下讓focus設定完成再讀
	}
	//動態調校睡眠時間第一版
	//if (m_delay_focus_counter > 0){
	//	Sleep(10);
	//	m_delay_focus_counter--;//不preview的時候前幾張可能會移動的不夠快。//其實是跟距離有關
	//}
	//動態調校睡眠時間第二版
	//其實是跟距離有關
	Sleep(m_wait_for_manual_focus_done_delay);
}

int IDSCamCapturer::getFocus(){
	m_focusValue = -1;
	pushCmd(get_focus_value);
	while (m_focusValue == -1){
		Sleep(10);
	}
	return m_focusValue;
}

string IDSCamCapturer::getCurrentCmd(){
	return m_cmd_queue.pop();
}


void IDSCamCapturer::disCamCmdFunc(){
	int cmd = no_cmd;

	while ( cmd != end_procedure ){
		// Reduces high cpu load
		Sleep(1);
		// get all messages
		MSG msg;
		int boRet = PeekMessage(&msg, NULL /*m_hwndDisp*/, 0, 0, PM_REMOVE);
		if (boRet == 0)  // WM_QUIT
		{
		}
		else if (boRet == -1)    // error
		{
		}
		else
		{
			// forward the messages to the window procedure
			DispatchMessage(&msg);
		}
		//處理命令
		if (m_cmd_queue.size() > 0){
			//cmd = getCurrentCmd();
			stringstream ss(getCurrentCmd());
			while (ss >> cmd){
				string content;
				getline(ss, content, CMD_END_SIGNAL); //再讀內容

				switch (cmd){
				case no_cmd:
					break;
				case init:
				{
					LOG_TRACE(m_class_name, "init");
					DISAPI_CreateDisplayWindow();
				}
				break;
				case open_camera:
				{
					if (DISAPI_OpenCamera()){
						LOG_DEBUG(m_class_name, "目前相機:");
						LOG_DEBUG(m_class_name, "Model:%s colorMode=%d", m_si.strSensorName, m_si.nColorMode);
						LOG_DEBUG(m_class_name, "SerNo:%s", m_ci.SerNo);
						LOG_DEBUG(m_class_name, "ID:%d", m_ci.Select);
						//RECT rc;
						//SetWindowPos(m_hwndDisp, NULL, 0, 0, m_nDispSizeX, m_nDispSizeY, SWP_NOMOVE | SWP_NOZORDER);
						//GetClientRect(m_hwndDisp, &rc);
						//SetWindowPos(m_hwndDisp, NULL, 0, 0,
						//	2 * m_nDispSizeX - (rc.right - rc.left),
						//	2 * m_nDispSizeY - (rc.bottom - rc.top),
						//	SWP_NOMOVE | SWP_NOZORDER);
						//ShowWindow(m_hwndDisp, SW_HIDE);
						//return 0;
						//設定成640*480
						//DISAPI_SetImageSize(DEFAULT_IMAGE_WIDTH, DEFAULT_IMAGE_HEIGHT);					
						DISAPI_SetImageSizeWithID(DEFAULT_640_480_30FPS);
						m_openResult = Success;
						EnterCriticalSection(&m_lock);
						b_openDone = true;
						LeaveCriticalSection(&m_lock);
					}
					else
					{
						LOG_DEBUG(m_class_name, "ERROR:  can't open camera!");
						//return -1;
						m_openResult = OpenFail;
						EnterCriticalSection(&m_lock);
						b_openDone = true;
						LeaveCriticalSection(&m_lock);
					}
				}
				break;
				case close_camera:
					DISAPI_CloseCamera();
					b_openDone = false;
					m_openResult = Success;
					break;
				case set_color:
					m_output_channel = (ImageChannel)CommandBuilder::getInt(content);
					if (m_hCam != 0){ //如果是在開著相機的情況下再來調
						if (m_isLive)
							is_StopLiveVideo(m_hCam, IS_WAIT);
						DISAPI_InitDisplayMode();
						if (m_isLive)
							is_CaptureVideo(m_hCam, IS_DONT_WAIT);
					}
					break;
				case start_preview:
					toggleCapture(true);
					break;
				case stop_preview:
					toggleCapture(false);
					cvDestroyWindow(PREVIEW_WINDOW_TITLE);
					break;
				case start_capture:
				{
					m_bNeedStop = true;
					m_numOfCapture = CommandBuilder::getInt(content);
					if (m_receiver)
						m_receiver->onStart();
					toggleCapture(true);
					break;
				}
				case stop_capture:
				{
					m_numOfCapture = 0;
					toggleCapture(false);
					if (m_receiver)
						m_receiver->onStop();
					break;
				}
				case end_procedure:
					DISAPI_DeleteDisplayWindow();
					m_hwndDisp = NULL;
					break;
				case enable_auto_focus:
					DISAPI_AUTOFOCUS(true);
					break;
				case disable_auto_focus:
					DISAPI_AUTOFOCUS(false);
					break;
				case read_manual_focus_spec:
					DISAPI_ReadManualFocusSpec();
					break;
				case focus_once:
					DISAPI_FOCUS_ONCE();
					break;
				case get_focus_value:
					DISAPI_GetManualFocusValue();
					break;
				case set_manual_focus_distance:
				{
					//LOG_TRACE(m_class_name, "in");
					UINT data = CommandBuilder::getUINT(content);
					DISAPI_SetManualFocus(data);
					//LOG_TRACE(m_class_name, "set_manual_focus_distance:%d", data);
				}
					break;
				case show_image_size_list:
					DISAPI_ShowImageSize();
					break;
				case set_image_size:
				{
					int newSizeX, newSizeY;
					CommandBuilder::getInt(content, newSizeX, newSizeY);
					DISAPI_SetImageSize(newSizeX, newSizeY);
				}
					break;
				case enable_auto_sensor_gain_shutter:
					DISAPI_SetAutoSensorGainShutter(true);
					break;
				case disable_auto_sensor_gain_shutter:
					DISAPI_SetAutoSensorGainShutter(false);
					break;
				case exposure_cap:
					DISAPI_ExposureCap();
					break;
				case set_exposure:
				{
					double exposureTime = CommandBuilder::getDouble(content);
					DISAPI_SetExposure(exposureTime);
				}
					break;
				case inquire_gain:
				{
					int gainType, gainValue;
					CommandBuilder::getInt(content, gainType, gainValue);
					DISAPI_InquireGainFactor(gainType, gainValue);
				}
					break;
				case set_gain_factor:
				{
					int gainType, gainValue;
					CommandBuilder::getInt(content, gainType, gainValue);
					DISAPI_setGainFactor(gainType, gainValue);
				}
					break;
				case get_gain:
					DISAPI_GetGain();
					break;
				case set_auto_focus_area:
				{
					int x, y, w, h;
					CommandBuilder::getInt(content, x, y, w, h);
					DISAPI_SetFocusArea(x, y, w, h);
				}
					break;
				}
			}
		}
	}
	LOG_TRACE(m_class_name, "Exit cmd thread");
}

// =====================================================================================================================
// DIS Camera API
// =====================================================================================================================

static BOOL ProcessuEyeMessages(UINT msg, WPARAM wParam, LPARAM lParam)
{
	BOOL boRet = FALSE;
	switch (msg)
	{
	case IS_UEYE_MESSAGE:
		switch (wParam)
		{
		case IS_FRAME:
			//LOG_TRACE("DISCamCapturer", "IS_FRAME");
			IDSCamCapturer::getInstance()->captureImg();
			break;

		case IS_CAPTURE_STATUS:
			LOG_TRACE("DISCamCapturer", "IS_CAPTURE_STATUS %d", lParam);
			Beep(4000, 10);
			break;

		case IS_DEVICE_STATUS_CHANGED:
			LOG_TRACE("DISCamCapturer", "IS_DEVICE_STATUS_CHANGED %d", lParam);
			break;

		case IS_DEVICE_RECONNECTED:
			LOG_TRACE("DISCamCapturer", "IS_DEVICE_RECONNECTED %d", lParam);
			Beep(1000, 200);
			break;

		case IS_MEMORY_MODE_FINISH:
			break;

		case IS_DEVICE_REMOVED:
			LOG_TRACE("DISCamCapturer", "IS_DEVICE_REMOVED %d", lParam);
			Beep(3000, 200);
			break;

		case IS_DEVICE_REMOVAL:
			LOG_TRACE("DISCamCapturer", "IS_DEVICE_REMOVAL %d", lParam);
			break;

		case IS_NEW_DEVICE:
			LOG_TRACE("DISCamCapturer", "IS_NEW_DEVICE %d", lParam);
			break;
			
		case IS_AUTOFOCUS_FINISHED: //Spec specify this is XS only, but had never been called
			LOG_TRACE("DISCamCapturer", "IS_AUTOFOCUS_FINISHED %d", lParam);
			break;
		}   // end switch(pmsg->wParam)

		// tell that this message has been processed
		boRet = TRUE;
		break;  // end case IS_UEYE_MESSAGE:
	}   // end switch(msg)

	return boRet;
}

static LRESULT WINAPI ConsoleDispWndProc(HWND hwnd, UINT msg, WPARAM wParam, LPARAM lParam)
{
	PAINTSTRUCT ps;
	RECT rc;	
	switch (msg)
	{
	case IS_UEYE_MESSAGE:
		ProcessuEyeMessages(msg, wParam, lParam);
		return 0;

	case WM_CREATE:
		// Initialize the window. 
		LOG_DEBUG("DISCamCapturer", "WM_CREATE");
		return 0;

	case WM_ERASEBKGND:
		// we need to refresh the background only if live or
		// display mode is off
		LOG_DEBUG("DISCamCapturer", "WM_ERASEBKGND");
		return 1;

	default:
		return DefWindowProc(hwnd, msg, wParam, lParam);
	}
	return 0;
}

//************************************
// Method:    DISAPI_setImageSize
// FullName:  DISCamCapturer::DISAPI_setImageSize
// Access:    public 
// Returns:   int
// 註解: 修改攝影機參數, uEye XS的640*480畫面會比較廣，目前選8號，與9號的差異是9號速度應更快。
// Parameter: int width 寬
// Parameter: int height 高
//************************************
int IDSCamCapturer::DISAPI_SetImageSize(int width, int height){
	int nRet;
	//取出所支援的格式
	// Get number of available formats and size of list
	UINT count;
	UINT bytesNeeded = sizeof(IMAGE_FORMAT_LIST);
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_GET_NUM_ENTRIES, &count, 4);
	bytesNeeded += (count - 1) * sizeof(IMAGE_FORMAT_INFO);
	void* ptr = malloc(bytesNeeded);

	//創建並填寫列表
	IMAGE_FORMAT_LIST* pformatList = (IMAGE_FORMAT_LIST*)ptr;
	pformatList->nSizeOfListEntry = sizeof(IMAGE_FORMAT_INFO);
	pformatList->nNumListElements = count;
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_GET_LIST, pformatList, bytesNeeded);

	//讀取格式
	IMAGE_FORMAT_INFO formatInfo;
	boolean isSet = false;
	LOG_TRACE(m_class_name, "== 設定相機格式 ==");
	for (int i = 0; i < count; i++){
		formatInfo = pformatList->FormatInfo[i];
		//LOG_TRACE(m_class_name, "%d, %d, input %d, %d", formatInfo.nWidth, formatInfo.nHeight, width, height);
		if (formatInfo.nWidth == width && formatInfo.nHeight == height) {
			isSet = true;
			LOG_TRACE(m_class_name, "%d: w:%d, h:%d %s", i, width, height, formatInfo.strFormatName);
			m_nSizeX = formatInfo.nWidth;
			m_nSizeY = formatInfo.nHeight;
			if (m_isLive) //有在run的話停一下
				is_StopLiveVideo(m_hCam, IS_WAIT);
			nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_SET_FORMAT, &formatInfo.nFormatID, 4);
			DISAPI_InitDisplayMode();
			if (m_isLive) //有在run的話停一下
				is_CaptureVideo(m_hCam, IS_DONT_WAIT);
			break;
		}
	}

	free(ptr);

	if (!isSet){
		LOG_TRACE(m_class_name, "所輸入的格式不支援");
	}

	/*
	//設定為8號
	formatInfo = pformatList->FormatInfo[8];
	m_nSizeX = formatInfo.nWidth;
	m_nSizeY = formatInfo.nHeight;
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_SET_FORMAT, &formatInfo.nFormatID, 4);
	DISAPI_InitDisplayMode();
	*/

	return nRet;
}

int IDSCamCapturer::DISAPI_SetImageSizeWithID(int formatId){
	int nRet;
	//取出所支援的格式
	// Get number of available formats and size of list
	UINT count;
	UINT bytesNeeded = sizeof(IMAGE_FORMAT_LIST);
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_GET_NUM_ENTRIES, &count, 4);
	bytesNeeded += (count - 1) * sizeof(IMAGE_FORMAT_INFO);
	void* ptr = malloc(bytesNeeded);

	//創建並填寫列表
	IMAGE_FORMAT_LIST* pformatList = (IMAGE_FORMAT_LIST*)ptr;
	pformatList->nSizeOfListEntry = sizeof(IMAGE_FORMAT_INFO);
	pformatList->nNumListElements = count;
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_GET_LIST, pformatList, bytesNeeded);

	//讀取格式
	IMAGE_FORMAT_INFO formatInfo;
	boolean isSet = false;
	LOG_TRACE(m_class_name, "== 設定相機格式 ==");
	for (int i = 0; i < count; i++){
		formatInfo = pformatList->FormatInfo[i];
		if (formatInfo.nFormatID == formatId) {
			isSet = true;
			LOG_TRACE(m_class_name, "%d: w:%d, h:%d %s formatId:%d", i, formatInfo.nWidth, formatInfo.nHeight, formatInfo.strFormatName, formatInfo.nFormatID);
			m_nSizeX = formatInfo.nWidth;
			m_nSizeY = formatInfo.nHeight;
			if (m_isLive) //有在run的話停一下
				is_StopLiveVideo(m_hCam, IS_WAIT);
			nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_SET_FORMAT, &formatInfo.nFormatID, 4);
			if (formatId == DEFAULT_640_480_30FPS || formatId == DEFAULT_800_480_30FPS){
				double newFPS;
				nRet = is_SetFrameRate(m_hCam, 30.0, &newFPS);
				LOG_TRACE(m_class_name, "%f", newFPS);
			}

			DISAPI_InitDisplayMode();
			if (m_isLive) //有在run的話停一下
				is_CaptureVideo(m_hCam, IS_DONT_WAIT);
			break;
		}
	}

	free(ptr);

	if (!isSet){
		LOG_TRACE(m_class_name, "所輸入的格式不支援");
	}
	return nRet;
}

int IDSCamCapturer::DISAPI_ShowImageSize(){
	int nRet;
	//取出所支援的格式
	// Get number of available formats and size of list
	UINT count;
	UINT bytesNeeded = sizeof(IMAGE_FORMAT_LIST);
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_GET_NUM_ENTRIES, &count, 4);
	bytesNeeded += (count - 1) * sizeof(IMAGE_FORMAT_INFO);
	void* ptr = malloc(bytesNeeded);

	//創建並填寫列表
	IMAGE_FORMAT_LIST* pformatList = (IMAGE_FORMAT_LIST*)ptr;
	pformatList->nSizeOfListEntry = sizeof(IMAGE_FORMAT_INFO);
	pformatList->nNumListElements = count;
	nRet = is_ImageFormat(m_hCam, IMGFRMT_CMD_GET_LIST, pformatList, bytesNeeded);

	//讀取格式
	IMAGE_FORMAT_INFO formatInfo;
	LOG_TRACE(m_class_name, "== 支援相機格式 ==");
	for (int i = 0; i < count; i++){
		formatInfo = pformatList->FormatInfo[i];
		LOG_TRACE(m_class_name, "%d: %s FID:%d", i, formatInfo.strFormatName, formatInfo.nFormatID);
		//LOG_TRACE(m_class_name, "%d: %s", i, formatInfo.strFormatName);
	}

	free(ptr);

	return nRet;
}

int IDSCamCapturer::DISAPI_FOCUS_ONCE(){
	//觸發一次對焦
	LOG_TRACE(m_class_name, "auto focus once");

	int nRet = is_Focus(m_hCam, FOC_CMD_SET_ENABLE_AUTOFOCUS_ONCE, NULL, 0);

	//Get autofocus status
	//nRet = 0;
	//INT nValue = 0;

	//不是很可靠，改成直接睡三秒
	//while (nValue != FOC_STATUS_FOCUSED){
	//	nRet = is_Focus(m_hCam, FOC_CMD_GET_AUTOFOCUS_STATUS, (void*)&nValue, sizeof(nValue));
	//	if (nValue == FOC_STATUS_FOCUSED){
	//		LOG_TRACE(m_class_name, "auto focus once success!");
	//	} else {
	//		LOG_TRACE(m_class_name, "FOC_CMD_GET_AUTOFOCUS_STATUS:%d", nValue);
	//	}
	//	Sleep(100);
	//}

	/*UINT focus_distance;

	int nR = is_Focus(m_hCam, FOC_CMD_GET_DISTANCE, &focus_distance, sizeof(focus_distance));
	if (nR == IS_SUCCESS)
	{
		LOG_TRACE(class_name, "current focus distance is %d", focus_distance);
	}
	else {
		LOG_TRACE(class_name, "get focus distance fail");
	}*/

	return nRet;
}

int IDSCamCapturer::DISAPI_GetManualFocusValue(){
	INT nRet = 0;
	INT nValue = 0;
	nRet = is_Focus(m_hCam, FOC_CMD_GET_MANUAL_FOCUS, &nValue, sizeof(nValue));
	if (nRet == IS_SUCCESS)
	{
		;// LOG_TRACE(m_class_name, "FOC_CMD_GET_MANUAL_FOCUS %d", nValue);
	}
	m_focusValue = nValue;
	return nRet;
}

int IDSCamCapturer::DISAPI_AUTOFOCUS(boolean isAuto)
{
	int nRet;
	UINT uiCaps = 0;
	if (isAuto){
		//查詢相機是否支援自動對焦
		nRet = is_Focus(m_hCam, FDT_CMD_GET_CAPABILITIES, &uiCaps, sizeof(uiCaps));

		if (nRet == IS_SUCCESS && (uiCaps & FOC_CAP_AUTOFOCUS_SUPPORTED))
		{
			//若支援，啟動
			nRet = is_Focus(m_hCam, FOC_CMD_SET_ENABLE_AUTOFOCUS, NULL, 0);
			LOG_TRACE(m_class_name, "enable auto focus");
		}
	}
	else{
		//查詢相機是否支援手動對焦
		nRet = is_Focus(m_hCam, FDT_CMD_GET_CAPABILITIES, &uiCaps, sizeof(uiCaps));

		if (nRet == IS_SUCCESS && (uiCaps & FOC_CAP_MANUAL_SUPPORTED))
		{
			//若支援手動，關閉自動對焦
			nRet = is_Focus(m_hCam, FOC_CMD_SET_DISABLE_AUTOFOCUS, NULL, 0);
			LOG_TRACE(m_class_name, "disable auto focus");
		}

	}
	return nRet;
}

int IDSCamCapturer::DISAPI_ReadManualFocusSpec(){
	UINT uiCaps = 0;
	int nRet = is_Focus(m_hCam, FDT_CMD_GET_CAPABILITIES, &uiCaps, sizeof(uiCaps));
	if (nRet == IS_SUCCESS && (uiCaps & FOC_CAP_MANUAL_SUPPORTED))
	{
		nRet = is_Focus(m_hCam, FOC_CMD_GET_MANUAL_FOCUS_MIN, &m_minFocus, sizeof(m_minFocus));
		if (nRet == IS_SUCCESS)
		{
			LOG_TRACE(m_class_name, "min focus %d", m_minFocus);
		}
		nRet = is_Focus(m_hCam, FOC_CMD_GET_MANUAL_FOCUS_MAX, &m_maxFocus, sizeof(m_maxFocus));
		if (nRet == IS_SUCCESS)
		{
			LOG_TRACE(m_class_name, "max focus %d", m_maxFocus);
		}
		nRet = is_Focus(m_hCam, FOC_CMD_GET_MANUAL_FOCUS_INC, &m_FocusInc, sizeof(m_FocusInc));
		if (nRet == IS_SUCCESS)
		{
			LOG_TRACE(m_class_name, "focus inc %d", m_FocusInc);
		}		
	}
	DISAPI_GetManualFocusValue();
	//是否可用取得目前focus焦距 xs這台好像是不行
	/*if (nRet == IS_SUCCESS && (uiCaps & FOC_CAP_GET_DISTANCE))
		LOG_TRACE(m_class_name, "FOC_CAP_GET_DISTANCE:true");
	else
		LOG_TRACE(m_class_name, "FOC_CAP_GET_DISTANCE:false");*/
	return nRet;
}

int IDSCamCapturer::DISAPI_SetFocusArea(int x, int y, int w, int h){
	/* set autofocus zone*/
	IS_RECT focusZoneRect;
	focusZoneRect.s32X = x;
	focusZoneRect.s32Y = y;
	focusZoneRect.s32Width = w;
	focusZoneRect.s32Height = h;

	INT nRet = is_Focus(m_hCam, FOC_CMD_SET_AUTOFOCUS_ZONE_AOI, (void*)&focusZoneRect,
		sizeof(focusZoneRect));
	if (nRet == IS_SUCCESS)
	{
		LOG_TRACE(m_class_name, "set auto focus area success!");
	}

	/* get autofocus zone */
	nRet = is_Focus(m_hCam, FOC_CMD_GET_AUTOFOCUS_ZONE_AOI, (void*)&focusZoneRect,
		sizeof(focusZoneRect));
	if (nRet == IS_SUCCESS)
	{
		LOG_TRACE(m_class_name, "current auto focus window %d %d, %d %d", focusZoneRect.s32X,
			focusZoneRect.s32Y,
			focusZoneRect.s32Width,
			focusZoneRect.s32Height);
	}
	return nRet;
}

int IDSCamCapturer::DISAPI_ExposureCap(){
	UINT uiCaps = 0;
	int nRet = is_Exposure(m_hCam, IS_EXPOSURE_CMD_GET_CAPS, &uiCaps, sizeof(uiCaps));
	if (nRet == IS_SUCCESS)
	{
		LOG_DEBUG(m_class_name,"cap %d", uiCaps);
		if ((uiCaps & IS_EXPOSURE_CAP_EXPOSURE))
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_EXPOSURE:true");
		else
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_EXPOSURE:false");
		if ((uiCaps & IS_EXPOSURE_CAP_FINE_INCREMENT))
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_FINE_INCREMENT:true");
		else
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_FINE_INCREMENT:false");
		if ((uiCaps & IS_EXPOSURE_CAP_LONG_EXPOSURE))
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_LONG_EXPOSURE:true");
		else
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_LONG_EXPOSURE:false");
		if ((uiCaps & IS_EXPOSURE_CAP_DUAL_EXPOSURE))
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_DUAL_EXPOSURE:true");
		else
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_DUAL_EXPOSURE:false");
	}

	//設定gain值
	//nRet = is_SetHardwareGain(m_hCam, 100, 100, 100, 100);
	return nRet;
}

int IDSCamCapturer::DISAPI_SetExposure(double exposure_time){
	UINT uiCaps = 0;
	int nRet = is_Exposure(m_hCam, IS_EXPOSURE_CMD_GET_CAPS, &uiCaps, sizeof(uiCaps));
	if (nRet == IS_SUCCESS)
	{
		LOG_DEBUG(m_class_name, "cap %d", uiCaps);
		if ((uiCaps & IS_EXPOSURE_CAP_EXPOSURE)){
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_EXPOSURE:true");
			//設定exposure時間(ms) (0為最長)
			nRet = is_Exposure(m_hCam, IS_EXPOSURE_CMD_SET_EXPOSURE, &exposure_time, sizeof(exposure_time));
		}else
			LOG_DEBUG(m_class_name, "IS_EXPOSURE_CAP_EXPOSURE:false");
	}	
	return nRet;
}

int IDSCamCapturer::DISAPI_SetManualFocus(UINT distance){
	if (m_maxFocus == 0)
		DISAPI_ReadManualFocusSpec();
	if (distance < m_minFocus)
		distance = m_minFocus;
	if (distance > m_maxFocus)
		distance = m_maxFocus;
	//應再考慮增量，但此處為1，暫不考慮
	m_wait_for_manual_focus_done_delay = abs((int)distance - m_focusValue);
	//LOG_TRACE(m_class_name, "m_wait_for_manual_focus_done_delay:%d", m_wait_for_manual_focus_done_delay);

	m_config_manual_focus = distance;

	int nRet = is_Focus(m_hCam, FOC_CMD_SET_MANUAL_FOCUS, &distance, sizeof(distance));
	if (nRet == IS_SUCCESS)
	{
		;// LOG_TRACE(m_class_name, "set focus to %d", distance);
	}
	else{
		LOG_TRACE(m_class_name, "fail to set focus to %d", distance);
	}

	m_focusValue = distance;
	//DISAPI_GetManualFocusValue(); //Jim覺得問了跟沒問一樣

	//int nValue;
	//nRet = is_Focus(m_hCam, FOC_CMD_GET_MANUAL_FOCUS, &nValue, sizeof(nValue));
	//if (nRet == IS_SUCCESS)
	//{
	//	;// LOG_TRACE(m_class_name, "FOC_CMD_GET_MANUAL_FOCUS %d", nValue);
	//}
	//else{
	//	LOG_TRACE(m_class_name, "fail to read FOC_CMD_GET_MANUAL_FOCUS %d", nValue);
	//}
	//if (m_isPreview || m_delay_focus_counter > 0){
	//	Sleep(20); //在Preview的時候好像會太快讀取，睡一下讓focus設定完成再讀
	//	m_delay_focus_counter--;//不preview的時候前幾張可能會移動的不夠快
	//	//這邊搞不好是睡了的話也會把相機暫停的thread, 睡在外面會比較好一點。
	//}
	
	b_setFocus = true;
	return nRet;
}

void IDSCamCapturer::startNonStopMode()
{
	b_nonStopMode = true;
	startFrameCapture(1);
}

void IDSCamCapturer::stopNonStopMode()
{
	b_nonStopMode = false;
	stopFrameCapture();
}

void IDSCamCapturer::onSuspend()
{
	LOG_DEBUG(m_class_name, "onSuspend");
	closeCamera();
}

void IDSCamCapturer::onResume()
{
	LOG_DEBUG(m_class_name, "onResume");
	Sleep(3000);
	openCamera(0);

	if (m_config_manual_focus != 0)
		setFocus(m_config_manual_focus);
}

void IDSCamCapturer::setROI(int x, int y, int width, int height)
{
	m_roi_x = x;
	m_roi_y = y;
	m_roi_width = width;
	m_roi_height = height;
	LOG_TRACE(m_class_name, "set ROI %d, %d, %d, %d", m_roi_x, m_roi_y, m_roi_width, m_roi_height);
}

BOOL IDSCamCapturer::DISAPI_CreateDisplayWindow()
{
	LOG_TRACE(m_class_name, "DISAPI_CreateDisplayWindow");
	WNDCLASSEX wcx;
	HMODULE hInstance = GetModuleHandle(NULL);
	if (GetClassInfoEx(hInstance, CONSOLEDISPCLASS, &wcx) == 0)
	{
		// Fill in the window class structure with parameters that describe the main window. 
		wcx.cbSize = sizeof(wcx);          // size of structure 
		wcx.style = CS_HREDRAW | CS_NOCLOSE | CS_SAVEBITS | CS_VREDRAW | WS_OVERLAPPED;
		wcx.lpfnWndProc = ConsoleDispWndProc;   // points to window procedure 
		wcx.cbClsExtra = 0;                    // no extra class memory 
		wcx.cbWndExtra = 0;                    // no extra window memory 
		wcx.hInstance = hInstance;            // handle to instance 
		wcx.hIcon = NULL;                 // no icon
		wcx.hCursor = NULL;                 // no cursor
		wcx.lpszMenuName = NULL;                 // name of menu resource 
		wcx.lpszClassName = CONSOLEDISPCLASS;     // name of window class 
		wcx.hIconSm = NULL;                 // small class icon 
		wcx.hbrBackground = NULL;

		// Register the window class. 
		m_atom = RegisterClassEx(&wcx);

		if (m_atom != NULL)
		{
			// create our display window
			m_hwndDisp = CreateWindow(CONSOLEDISPCLASS,        // name of window class 
				"Camera display window",  // title-bar string 
				WS_OVERLAPPEDWINDOW,      // top-level window 
				CW_USEDEFAULT,            // default horizontal position 
				CW_USEDEFAULT,            // default vertical position 
				640,             // default width 
				480,             // default height 
				(HWND)NULL,              // no owner window 
				(HMENU)NULL,             // use class menu 
				hInstance,                // handle to application instance 
				(LPVOID)NULL);            // no window-creation data 

			if (!m_hwndDisp)
			{
				DWORD a = GetLastError();
				LPVOID lpMsgBuf;
				FormatMessage(FORMAT_MESSAGE_ALLOCATE_BUFFER |
					FORMAT_MESSAGE_FROM_SYSTEM |
					FORMAT_MESSAGE_IGNORE_INSERTS,
					NULL, a,
					MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT), // Default language
					(LPTSTR)&lpMsgBuf, 0, NULL);
				// Free the buffer.
				LocalFree(lpMsgBuf);
				::UnregisterClass(CONSOLEDISPCLASS, hInstance);
				m_atom = NULL;
			}   // end if (!m_hwndDisp)
		}   // end if(m_atom != NULL)
	}   // end if (GetClassInfoEx (hinstance, 

	return (m_atom != NULL);
}

BOOL IDSCamCapturer::DISAPI_DeleteDisplayWindow()
{
	LOG_TRACE(m_class_name, "DISAPI_DeleteDisplayWindow");
	BOOL boRet = FALSE;

	if (m_atom != NULL)
	{
		HMODULE hInstance = GetModuleHandle(NULL);

		SendMessage(m_hwndDisp, WM_CLOSE, 0, 0);
		SendMessage(m_hwndDisp, WM_DESTROY, 0, 0);

		UnregisterClass(CONSOLEDISPCLASS, hInstance);

		m_atom = NULL;
		m_hwndDisp = NULL;
	}

	return boRet;
}

INT IDSCamCapturer::DISAPI_InitCamera(HIDS *hCam, HWND hWnd)
{
	LOG_TRACE(m_class_name, "DISAPI_InitCamera");
	INT nRet = is_InitCamera(hCam, hWnd);
	/************************************************************************************************/
	/*                                                                                              */
	/*  If the camera returns with "IS_STARTER_FW_UPLOAD_NEEDED", an upload of a new firmware       */
	/*  is necessary. This upload can take several seconds. We recommend to check the required      */
	/*  time with the function is_GetDuration().                                                    */
	/*                                                                                              */
	/*  In this case, the camera can only be opened if the flag "IS_ALLOW_STARTER_FW_UPLOAD"        */
	/*  is "OR"-ed to m_hCam. This flag allows an automatic upload of the firmware.                 */
	/*                                                                                              */
	/************************************************************************************************/
	if (nRet == IS_STARTER_FW_UPLOAD_NEEDED)
	{
		// Time for the firmware upload = 25 seconds by default
		INT nUploadTime = 25000;
		is_GetDuration(*hCam, IS_STARTER_FW_UPLOAD, &nUploadTime);

		char Str1[] = { "This camera requires a new firmware. The upload will take about" };
		char Str2[] = { "seconds. Please wait ..." };
		char Str3[100];
		sprintf(Str3, "%s %d %s", Str1, nUploadTime / 1000, Str2);
		MessageBox(NULL, Str3, "", MB_ICONWARNING);

		// Try again to open the camera. This time we allow the automatic upload of the firmware by
		// specifying "IS_ALLOW_STARTER_FIRMWARE_UPLOAD"
		*hCam = (HIDS)(((INT)*hCam) | IS_ALLOW_STARTER_FW_UPLOAD);
		nRet = is_InitCamera(hCam, hWnd);
	}
	else{
		LOG_TRACE(m_class_name, "DISAPI_InitCamera return code: %d", nRet);
	}

	return nRet;
}

void IDSCamCapturer::DISAPI_GetMaxImageSize(INT *pnSizeX, INT *pnSizeY)
{
	LOG_TRACE(m_class_name, "DISAPI_GetMaxImageSize");
	// Check if the camera supports an arbitrary AOI
	// Only the ueye xs does not support an arbitrary AOI
	INT nAOISupported = 0;
	BOOL bAOISupported = TRUE;
	if (is_ImageFormat(m_hCam,
		IMGFRMT_CMD_GET_ARBITRARY_AOI_SUPPORTED,
		(void*)&nAOISupported,
		sizeof(nAOISupported)) == IS_SUCCESS)
	{
		bAOISupported = (nAOISupported != 0);
	}

	if (bAOISupported)
	{
		// All other sensors
		// Get maximum image size
		SENSORINFO sInfo;
		is_GetSensorInfo(m_hCam, &sInfo);
		*pnSizeX = sInfo.nMaxWidth;
		*pnSizeY = sInfo.nMaxHeight;
		LOG_TRACE(m_class_name, "支援aoi，取得最大長寬 %d,%d", sInfo.nMaxWidth, sInfo.nMaxHeight);
	}
	else
	{
		// Only ueye xs
		// Get image size of the current format
		IS_SIZE_2D imageSize;
		is_AOI(m_hCam, IS_AOI_IMAGE_GET_SIZE, (void*)&imageSize, sizeof(imageSize));

		*pnSizeX = imageSize.s32Width;
		*pnSizeY = imageSize.s32Height;
		LOG_TRACE(m_class_name, "不支援aoi，取得長寬 %d,%d", imageSize.s32Width, imageSize.s32Height);
	}

	LOG_TRACE(m_class_name, "bMasterGain %d", m_si.bMasterGain);
	LOG_TRACE(m_class_name, "bRGain %d", m_si.bRGain);
	LOG_TRACE(m_class_name, "bGGain %d", m_si.bGGain);
	LOG_TRACE(m_class_name, "bBGain %d", m_si.bBGain);
	LOG_TRACE(m_class_name, "bGlobShutter %d", m_si.bGlobShutter);
}

int IDSCamCapturer::DISAPI_InitDisplayMode()
{
	LOG_TRACE(m_class_name, "DISAPI_InitDisplayMode");
	int nRet = IS_NO_SUCCESS;

	if (m_hCam == NULL)
	{
		return IS_NO_SUCCESS;
	}

	// if some image memory exist already then free it
	if (m_pcImageMemory != NULL)
	{
		nRet = is_FreeImageMem(m_hCam, m_pcImageMemory, m_nMemoryId);
	}

	m_pcImageMemory = NULL;

	switch (m_nDispModeSel)
	{
	case e_disp_mode_directdraw:
		// if initializiing the direct3d mode succeeded then
		// leave the switch tree else run through to bitmap mode
		nRet = is_SetDisplayMode(m_hCam,
			IS_SET_DM_DIRECT3D);
		if (nRet == IS_SUCCESS)
		{
			// setup the color depth to the current VGA settiqng
			nRet = is_GetColorDepth(m_hCam, &m_nBitsPerPixel, &m_nColorMode);
			break;
		}
		else
			m_nDispModeSel = e_disp_mode_bitmap;

	case e_disp_mode_bitmap:
		nRet = is_SetDisplayMode(m_hCam, IS_SET_DM_DIB);
		if (nRet == IS_SUCCESS)
		{
			/*
			if (m_si.nColorMode == IS_COLORMODE_BAYER)
			{
				// for color camera models use RGB24 mode
				m_nColorMode = IS_CM_BGR8_PACKED;
				m_nBitsPerPixel = 24;
			}
			else if (m_si.nColorMode == IS_COLORMODE_CBYCRY)
			{
				// for CBYCRY camera models use RGB32 mode
				m_nColorMode = IS_CM_BGRA8_PACKED;
				m_nBitsPerPixel = 32;
			}
			else
			{
				// for monochrome camera models use Y8 mode
				m_nColorMode = IS_CM_MONO8;
				m_nBitsPerPixel = 8;
			}
			*/
			//改成自定的格式
			if (m_output_channel == Color){
				m_nColorMode = IS_CM_BGRA8_PACKED;
				m_nBitsPerPixel = 32;
			}
			else if (m_output_channel == Binary){
				m_nColorMode = IS_CM_MONO8;
				m_nBitsPerPixel = 8;
			}

			// allocate an image memory.
			nRet = is_AllocImageMem(m_hCam,
				m_nSizeX,
				m_nSizeY,
				m_nBitsPerPixel,
				&m_pcImageMemory,
				&m_nMemoryId);
		}   // end if(nRet == IS_SUCCESS)
		break;
	}

	if (nRet == IS_SUCCESS)
	{
		// set the image memory only for the bitmap mode when allocated
		if (m_pcImageMemory != NULL)
			nRet = is_SetImageMem(m_hCam, m_pcImageMemory, m_nMemoryId);

		// set the desired color mode
		nRet = is_SetColorMode(m_hCam, m_nColorMode);
		// set the image size to capture
		IS_SIZE_2D imageSize;
		imageSize.s32Width = m_nSizeX;
		imageSize.s32Height = m_nSizeY;

		nRet = is_AOI(m_hCam, IS_AOI_IMAGE_SET_SIZE, (void*)&imageSize, sizeof(imageSize));
	}   // end if(nRet == IS_SUCCESS)

	return nRet;
}

BOOL IDSCamCapturer::DISAPI_OpenCamera()
{
	LOG_TRACE(m_class_name, "DISAPI_OpenCamera");
	int nRet;

	// init camera
	m_hCam = (HCAM)0;                           // open next camera
	nRet = DISAPI_InitCamera(&m_hCam, m_hwndDisp);    // init camera
	if (nRet == IS_SUCCESS)
	{
		is_GetCameraInfo(m_hCam, &m_ci);

		// retrieve original image size
		is_GetSensorInfo(m_hCam, &m_si);

		DISAPI_GetMaxImageSize(&m_width_max, &m_height_max);
		m_nSizeX = m_width_max;
		m_nSizeY = m_height_max;
		/*
		// calc the display size so that it is a integer fraction
		// of the sensor size and max 640 by 480
		int n = 1;
		do
		{
			m_nDispSizeX = m_nSizeX / n;
			n++;
		} while (m_nDispSizeX > 640);

		m_nDispSizeY = m_nSizeY / (n - 1);
		*/

		// setup the bitmap or directdraw display mode
		nRet = DISAPI_InitDisplayMode();

		if (nRet == IS_SUCCESS)
		{
			// Enable Messages
			nRet = is_EnableMessage(m_hCam, IS_DEVICE_REMOVED, m_hwndDisp);
			nRet = is_EnableMessage(m_hCam, IS_DEVICE_REMOVAL, m_hwndDisp);
			nRet = is_EnableMessage(m_hCam, IS_DEVICE_RECONNECTED, m_hwndDisp);
			nRet = is_EnableMessage(m_hCam, IS_NEW_DEVICE, m_hwndDisp);
			nRet = is_EnableMessage(m_hCam, IS_FRAME, m_hwndDisp);
			nRet = is_EnableMessage(m_hCam, IS_DEVICE_STATUS_CHANGED, m_hwndDisp);
			nRet = is_EnableMessage(m_hCam, IS_CAPTURE_STATUS, m_hwndDisp);
		}   // end if( nRet == IS_SUCCESS )
	}   // end if( nRet == IS_SUCCESS )

	return (nRet == IS_SUCCESS);
}

BOOL IDSCamCapturer::DISAPI_CloseCamera()
{
	BOOL boRet = FALSE;
	if (m_hCam != 0)
	{
		LOG_TRACE(m_class_name, "DISAPI_CloseCamera");
		is_EnableMessage(m_hCam, IS_DEVICE_REMOVED, NULL);
		is_EnableMessage(m_hCam, IS_DEVICE_REMOVAL, NULL);
		is_EnableMessage(m_hCam, IS_DEVICE_RECONNECTED, NULL);
		is_EnableMessage(m_hCam, IS_NEW_DEVICE, NULL);
		is_EnableMessage(m_hCam, IS_FRAME, NULL);
		is_EnableMessage(m_hCam, IS_DEVICE_STATUS_CHANGED, NULL);
		is_EnableMessage(m_hCam, IS_CAPTURE_STATUS, NULL);
		is_StopLiveVideo(m_hCam, IS_WAIT);
		if (m_pcImageMemory != NULL)
			is_FreeImageMem(m_hCam, m_pcImageMemory, m_nMemoryId);
		m_pcImageMemory = NULL;
		is_ExitCamera(m_hCam);
		m_hCam = NULL;
		boRet = TRUE;
		LOG_TRACE(m_class_name, "DISAPI_CloseCamera Done");
	}

	return boRet;
}

int IDSCamCapturer::DISAPI_SetAutoSensorGainShutter(boolean isAuto){
	// set auto exposure
	double dblEnable;
	double dblDummy;
	if (isAuto)
		dblEnable = 1;
	else
		dblEnable = 0;
	int nRet = is_SetAutoParameter(m_hCam, IS_SET_ENABLE_AUTO_SENSOR_GAIN_SHUTTER, &dblEnable, &dblDummy);
	if (nRet == IS_SUCCESS){
		LOG_TRACE(m_class_name, "set auto sensor gain shutter %d", isAuto);
	}
	return nRet;
}

int IDSCamCapturer::DISAPI_InquireGainFactor(int type, int value){
	int ret;
	switch (type){
	case master:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_MASTER_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_MASTER_GAIN_FACTOR %d", ret);
		break;
	case red:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_RED_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_RED_GAIN_FACTOR %d", ret);
		break;
	case blue:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_BLUE_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_BLUE_GAIN_FACTOR %d", ret);
		break;
	case green:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_GREEN_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_GREEN_GAIN_FACTOR %d", ret);
		break;
	}

	ret = is_SetHWGainFactor(m_hCam, IS_GET_MASTER_GAIN_FACTOR, value);
	LOG_TRACE(m_class_name, "IS_GET_MASTER_GAIN_FACTOR %d", ret);

	ret = is_SetHWGainFactor(m_hCam, IS_GET_RED_GAIN_FACTOR, value);
	LOG_TRACE(m_class_name, "IS_GET_RED_GAIN_FACTOR %d", ret);

	ret = is_SetHWGainFactor(m_hCam, IS_GET_BLUE_GAIN_FACTOR, value);
	LOG_TRACE(m_class_name, "IS_GET_BLUE_GAIN_FACTOR %d", ret);

	ret = is_SetHWGainFactor(m_hCam, IS_GET_GREEN_GAIN_FACTOR, value);
	LOG_TRACE(m_class_name, "IS_GET_GREEN_GAIN_FACTOR %d", ret);
	return 0;
}

int IDSCamCapturer::DISAPI_setGainFactor(int type, int value){
	int ret;
	switch (type){
	case master:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_MASTER_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_MASTER_GAIN_FACTOR %d", ret);
		break;
	case red:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_RED_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_RED_GAIN_FACTOR %d", ret);
		break;
	case blue:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_BLUE_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_BLUE_GAIN_FACTOR %d", ret);
		break;
	case green:
		ret = is_SetHWGainFactor(m_hCam, IS_INQUIRE_GREEN_GAIN_FACTOR, value);
		LOG_TRACE(m_class_name, "IS_INQUIRE_GREEN_GAIN_FACTOR %d", ret);
		break;
	}

	ret = is_SetHWGainFactor(m_hCam, IS_SET_MASTER_GAIN_FACTOR, ret);
	ret = is_SetHWGainFactor(m_hCam, IS_GET_MASTER_GAIN_FACTOR, value);
	LOG_TRACE(m_class_name, "IS_GET_MASTER_GAIN_FACTOR %d", ret);
	return 0;
}

int IDSCamCapturer::DISAPI_GetGain(){
	int ret;
	
	ret = is_SetHardwareGain(m_hCam, IS_GET_MASTER_GAIN, 0, 0, 0);
	LOG_TRACE(m_class_name, "IS_GET_MASTER_GAIN %d", ret);

	ret = is_SetHardwareGain(m_hCam, IS_GET_RED_GAIN, 0, 0, 0);
	LOG_TRACE(m_class_name, "IS_GET_RED_GAIN %d", ret);

	ret = is_SetHardwareGain(m_hCam, IS_GET_BLUE_GAIN, 0, 0, 0);
	LOG_TRACE(m_class_name, "IS_GET_BLUE_GAIN %d", ret); 

	ret = is_SetHardwareGain(m_hCam, IS_GET_GREEN_GAIN, 0, 0, 0);
	LOG_TRACE(m_class_name, "IS_GET_GREEN_GAIN %d", ret); 
	return 0;
}
// =====================================================================================================================
// End of DIS Camera API
// =====================================================================================================================

void IDSCamCapturer::toggleCapture(boolean isOpen){
	if (isOpen){ // 要開的情況，有人要開而在沒開的情況下就開
		if (m_isLive == false){
			m_isLive = true;
			is_CaptureVideo(m_hCam, IS_DONT_WAIT);
		}
	}
	else{ // 要關的情況，兩者都關的情況下再關
		if (m_numOfCapture == 0 && m_isPreview == false){
			m_isLive = false;
			is_StopLiveVideo(m_hCam, IS_WAIT);
		}
	}
}

boolean IDSCamCapturer::isOpenDone(){
	bool ret;
	EnterCriticalSection(&m_lock);
	ret = b_openDone;
	LeaveCriticalSection(&m_lock);
	return ret;
}

int IDSCamCapturer::focusOnce(){
	pushCmd(focus_once);
	int waitTime = 0;
	while (waitTime < 3000){
		Sleep(100);
		waitTime += 100 ;
	}

	printf("focus once done\n");
	return getFocus();
}

CaptureErrorType IDSCamCapturer::openCamera(int cameraNumber)
{
	pushCmd(open_camera);
	printf("init camera.");
	while (isOpenDone() == false){
		Sleep(100);
		printf(".");
	}
	printf("done\n");
	return m_openResult;
}

CaptureErrorType IDSCamCapturer::closeCamera()
{
	pushCmd(close_camera);
	return Success;
}

CaptureErrorType IDSCamCapturer::startFrameCapture(int num)
{
	//m_bNeedStop = true;
	//m_numOfCapture = num;
	//if (m_receiver)
	//	m_receiver->onStart();
	//pushCmd(start_capture, &num);
	startCapture(num);
	return Success;
}

void IDSCamCapturer::stopFrameCapture()
{
	m_bNeedStop = false;
	//m_numOfCapture = 0;   // 終止繼續呼叫imgInput
	pushCmd(stop_capture);	// 終止攝影機讀圖
	//if (m_receiver)
	//	m_receiver->onStop();
}

bool IDSCamCapturer::isCameraOpend()
{
	boolean isOpened = false;;
	if (m_hCam != 0)
		isOpened = true;
	return isOpened;
}

void IDSCamCapturer::setImageSubFolder(std::string folderPath)
{
	m_imageSubFolder = folderPath;
}

void IDSCamCapturer::setImageChannel(ImageChannel channel)
{
	stringstream outputCommand;
	string command = CommandBuilder::buildMulti(outputCommand, set_color, channel);
	m_cmd_queue.push(command);
}

void IDSCamCapturer::preview(int cameraIdx)
{
	LOG_TRACE(m_class_name, "start preview %d", cameraIdx);
	m_isPreview = true;
	pushCmd(start_preview);	
}

void IDSCamCapturer::stopPreview()
{
	LOG_TRACE(m_class_name, "stopPreview");
	m_isPreview = false;
	pushCmd(stop_preview);
}

void IDSCamCapturer::captureImg()
{
	//timeCounter.add();
	//timeCounter.printFPS(0,1);//印出fps
	//timeCounter.report();//歸零並印出
	//timeCounter.add();
	if (m_hCam != 0) {
		/*
		INT dummy;
		char *pLast;
		double fps = 0.0;

		if (is_FreezeVideo(m_hCam, IS_WAIT) == IS_SUCCESS) {
		m_Ret = is_GetActiveImageMem(m_hCam, &pLast, &dummy);
		m_Ret = is_GetImageMem(m_hCam, (void**)&pLast);

		}*/
		
		IplImage* tmpImg = cvCreateImageHeader(cvSize(m_nSizeX, m_nSizeY), IPL_DEPTH_8U, m_nBitsPerPixel/8);
		tmpImg->imageData = m_pcImageMemory;

		if (m_isPreview){
			cvNamedWindow(PREVIEW_WINDOW_TITLE, WINDOW_AUTOSIZE);
			cvShowImage(PREVIEW_WINDOW_TITLE, tmpImg);
		}

		if (m_receiver){ 
			if (m_numOfCapture > 0){
				//get Image
				Mat frameCopy, frame;
#if _WIN64
				frame = cvarrToMat(tmpImg);
#elif _WIN32
				frame = tmpImg;
#endif
				if (m_roi_x != -1){
					//應該要再加上roi超出原影像範圍的檢查
					frame(cv::Rect(m_roi_x, m_roi_y, m_roi_width, m_roi_height)).copyTo(frameCopy);
					//如果改到記憶體，則可能會造成一直丟同一張影像出來的錯誤, 因此應該改成上面copyTo的寫法
					//frameCopy = frame(cv::Rect(m_roi_x, m_roi_y, m_roi_width, m_roi_height));
				}else{
					frame.copyTo(frameCopy);
				}

				string command;
				CommandBuilder::buildOutputCommand(command, m_imageSubFolder, camera_shoot_num);
				m_receiver->imgInput(&frameCopy, &command);

				//此處release不會錯的原因，應該是因為丟進去block queue的時候，mat雖然被複制了，但裡面指到的data是同一塊，
				//而這邊的mat release是會減少reference count，因此被別人指到了，這邊是不會直接release資料的。
				frameCopy.release();
				if (!b_nonStopMode)
					m_numOfCapture--;
			} 
			if( m_bNeedStop && m_numOfCapture == 0) {
				stopFrameCapture();
			}
		}

		cvReleaseImageHeader(&tmpImg);
		cvWaitKey(1);		
	}
}
