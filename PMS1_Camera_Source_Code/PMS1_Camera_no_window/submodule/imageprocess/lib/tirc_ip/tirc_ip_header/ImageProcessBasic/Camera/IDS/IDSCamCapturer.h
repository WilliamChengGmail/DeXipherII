/**
* 檔案名稱: DisCamCapturer.h
* 檔案摘要: 因為同時有其他專案要用，從LiquidHeightDetection專案移除，並且修改成x64與x86通用
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2017/3/20
* 修改記錄：
*			版號: 0.0.1 修改日期: 2017/3/20
*			修改內容: 初始專案。
*			修改人: Jim
*/

#ifndef __DISCAM_CAPTURER_H_
#define __DISCAM_CAPTURER_H_
#include <Windows.h>
#include <queue>
#include "BlockQueue.h"
#include "ICapturer.h"
#include "log_init.h"
#include "IReceiver.h"
#include "uEye.h"
#include <mutex>
#include "ThreadSafeQueue.h"
#include "TimeCounter.h"
#include "WindowPowerMonitor.h"

#define CONSOLEDISPCLASS         "ConsoleDispClass"

#define DEFAULT_IMAGE_WIDTH 640//1280
#define DEFAULT_IMAGE_HEIGHT 480//720
#define DEFAULT_640_480_30FPS 31
#define DEFAULT_800_480_30FPS 32
#define DEFAULT_1280_720_15FPS 9
#define DEFAULT_1920_1080_15FPS 6

#define COLORMODE IS_CM_MONO8

using namespace std;

typedef enum _disp_mode
{
	e_disp_mode_bitmap = 0,
	e_disp_mode_directdraw
};

enum GainType {
	master = 0,
	red,
	blue,
	green
};

enum capture_cmd
{
	no_cmd,
	init,
	open_camera,
	close_camera,
	start_preview,
	stop_preview,
	end_procedure,
	start_capture,
	stop_capture,
	set_color,
	read_manual_focus_spec,
	enable_auto_focus,
	disable_auto_focus,
	set_manual_focus_distance,
	focus_once,
	get_focus_value,
	show_image_size_list,
	set_image_size,
	enable_auto_sensor_gain_shutter,
	disable_auto_sensor_gain_shutter,
	exposure_cap,
	set_exposure,
	inquire_gain,
	set_gain_factor,
	get_gain,
	set_auto_focus_area
};

class IDSCamCapturer : public ICapturer, public IPowerEventListener{
public:
	// c++ 11 single instance pattern;
	/*IDSCamCapturer(IDSCamCapturer const&) = delete;
	void operator=(IDSCamCapturer const&) = delete;*/
	IDSCamCapturer();
	~IDSCamCapturer();

	void pushCmd(capture_cmd cmd);
	string getCurrentCmd();
	int focusOnce();

	void IDSCamCapturer::startCapture(int captureNumber);
	void IDSCamCapturer::setAutoFocusArea(int x, int y, int w, int h);
	void IDSCamCapturer::setFocus(UINT distance);
	int IDSCamCapturer::getFocus();
	void IDSCamCapturer::inquireGain(int gain_type, int gain_value);
	void IDSCamCapturer::setGainFactor(int gain_type, int gain_value);
	void IDSCamCapturer::setExposure(double value);
	virtual void setImageSize(int w, int h) override;

	
	//ICapturer ======================
	virtual CaptureErrorType openCamera(int cameraNumber) override; // override 編譯期即檢查是否有成功覆寫
	virtual CaptureErrorType closeCamera() override;
	virtual CaptureErrorType startFrameCapture(int num) override;
	virtual void stopFrameCapture() override;
	virtual bool isCameraOpend() override;
	virtual void setImageSubFolder(std::string folderPath) override;
	virtual void setImageChannel(ImageChannel channel) override;
	virtual void preview(int cameraIdx) override;
	virtual void stopPreview() override;
	virtual void onSuspend() override;
	virtual void onResume() override;
	virtual void setROI(int x, int y, int width, int height) override;
	virtual void startNonStopMode() override;
	virtual void stopNonStopMode() override;
	virtual bool canChangeFocus() override { return true; }

	static IDSCamCapturer* getInstance()
	{
		if (instance == NULL){
			instance = new IDSCamCapturer();
		}
		return instance;
	}

	void captureImg();

	UINT getMinFocusValue() { return m_minFocus; }
	UINT getMaxFocusValue() { return m_maxFocus; }
	bool isReadFocusSpecDone() { return (m_FocusInc != 0); }
	bool isSetFocusDone() { return b_setFocus; }

private:
	// c++ 11 single instance pattern;
	//IDSCamCapturer();
	static IDSCamCapturer* instance;
	//private =====================
	void toggleCapture(boolean isOpen);	
	boolean isOpenDone();
	void disCamCmdFunc();
	static void disCamCmdThreadFunc(void* arg){
		((IDSCamCapturer*)arg)->disCamCmdFunc();
	}
	//DISAPI Func ======================
	BOOL DISAPI_CreateDisplayWindow();
	BOOL DISAPI_DeleteDisplayWindow();
	INT DISAPI_InitCamera(HIDS *hCam, HWND hWnd);
	void DISAPI_GetMaxImageSize(INT *pnSizeX, INT *pnSizeY);
	int DISAPI_InitDisplayMode();
	BOOL DISAPI_OpenCamera();
	BOOL DISAPI_CloseCamera();
	int DISAPI_SetAutoSensorGainShutter(boolean isAuto);
	int DISAPI_InquireGainFactor(int type, int value);
	int DISAPI_setGainFactor(int type, int value);
	int DISAPI_GetGain();
	int DISAPI_SetImageSize(int width, int height);
	int DISAPI_SetImageSizeWithID(int formatId);
	int DISAPI_ShowImageSize();
	int DISAPI_FOCUS_ONCE();
	int DISAPI_GetManualFocusValue();
	int DISAPI_AUTOFOCUS(boolean isAuto);
	int DISAPI_ReadManualFocusSpec();
	int DISAPI_SetFocusArea(int x, int y, int w, int h);
	int DISAPI_ExposureCap();
	int DISAPI_SetExposure(double exposure_time);
	int DISAPI_SetManualFocus(UINT distance);

	//DISAPI ======================
	HCAM            m_hCam;
	CAMINFO         m_ci;
	SENSORINFO      m_si;
	int             m_nSizeX, m_nSizeY;
	char*           m_pcImageMemory;
	int             m_nMemoryId;
	int             m_nColorMode;
	int             m_nBitsPerPixel;
	int             m_nDispModeSel;
	HWND            m_hwndDisp;
	ATOM            m_atom;
	UINT			m_minFocus;
	UINT			m_maxFocus = 0;
	UINT			m_FocusInc = 0;
	bool			b_setFocus = true;
	//UINT			m_manual_focus_distance;
	//end of DISAPI ================

	ThreadSafeQueue<string> m_cmd_queue;
	HANDLE			m_cmd_thread;

	int				m_numOfCapture = 0;
	string			m_imageSubFolder;
	boolean			m_isPreview = false;
	//int				m_newSizeX, m_newSizeY;
	boolean			m_isLive = false;
	boolean			m_bNeedStop = false; //需要發出停止訊號
	//double			m_exposure_time;
	UINT			m_config_manual_focus = 0;
	//int				m_gain_type = 0;
	//int				m_gain_value = 1;
	//int				m_auto_focus_area_x;
	//int				m_auto_focus_area_y;
	//int				m_auto_focus_area_w;
	//int				m_auto_focus_area_h;
	//TimeCounter timeCounter;

	int				m_roi_x = -1;
	int				m_roi_y = -1;
	int				m_roi_width = 0;
	int				m_roi_height = 0;

	bool			b_nonStopMode = false;

	boolean			b_openDone = false;
	int				m_focusValue = 0;
	CaptureErrorType m_openResult = Success;
	CRITICAL_SECTION   m_lock;

	int				m_delay_focus_counter = 3;
	unsigned int	m_wait_for_manual_focus_done_delay = 0;
	int				m_last_focus_value = 0;
};
#endif // __DISCAM_CAPTURER_H_