#ifndef AVT_VMBAPI_EXAMPLES_APICONTROLLER
#define AVT_VMBAPI_EXAMPLES_APICONTROLLER

#include <string>
#include <chrono>

#include "VimbaCPP/Include/VimbaCPP.h"

#include "FrameObserver.h"
//#include "CameraObserver.h"
#include "IAcquisitionStartListener.h"
#include "VimbaCameraListener.h"

namespace AVT {
namespace VmbAPI {
namespace Examples {

typedef enum _PixelFormatEnum
{
	PixelFormat_Mono8 = 17301505,
	PixelFormat_BayerGR8 = 17301512,
	PixelFormat_BayerRG8 = 17301513,
	PixelFormat_BayerGB8 = 17301514,
	PixelFormat_BayerBG8 = 17301515,
	PixelFormat_Mono12Packed = 17563654,
	PixelFormat_BayerGB12Packed = 17563691,
	PixelFormat_BayerGR12Packed = 17563692,
	PixelFormat_BayerRG12Packed = 17563693,
	PixelFormat_Mono10 = 17825795,
	PixelFormat_Mono12 = 17825797,
	PixelFormat_BayerBG10 = 17825807,
	PixelFormat_BayerGR12 = 17825808,
	PixelFormat_BayerRG12 = 17825809,
	PixelFormat_BayerGB12 = 17825810,
	PixelFormat_Mono14 = 17825829,
	PixelFormat_YUV411Packed = 34340894,
	PixelFormat_YUV422Packed = 34603039,
	PixelFormat_RGB8Packed = 35127316,
	PixelFormat_BGR8Packed = 35127317,
	PixelFormat_YUV444Packed = 35127328,
	PixelFormat_RGBA8Packed = 35651606,
	PixelFormat_BGRA8Packed = 35651607,
	PixelFormat_RGB10Packed = 36700184,
	PixelFormat_RGB12Packed = 36700186
} PixelFormatEnum;

typedef enum _AcquisitionModeEnum
{
	AcquisitionMode_Continuous = 1,
	AcquisitionMode_SingleFrame = 2,
	AcquisitionMode_MultiFrame = 3,
	AcquisitionMode_Recorder = 4
} AcquisitionModeEnum;

class ApiController : public IAcquisitionStartListener
{
  public:
    ApiController();
    ~ApiController();

    //
    // Starts the Vimba API and loads all transport layers
    //
    // Returns:
    //  An API status code
    //
    //VmbErrorType        StartUp();    
    
    //
    // Shuts down the API
    //
	//VmbErrorType        ShutDown();
    
    //
    // Opens the given camera
    // Sets the maximum possible Ethernet packet size
    // Adjusts the image format
    // Sets up the observer that will be notified on every incoming frame
    // Calls the API convenience function to start image acquisition
    // Closes the camera in case of failure
    //
    // Parameters:
    //  [in]    Config      A configuration struct including the camera ID and other settings
    //
    // Returns:
    //  An API status code
    //
	//VmbErrorType        StartContinuousImageAcquisition(const ProgramConfig& Config, IStopListener* stopListener);
    
    //
    // Calls the API convenience function to stop image acquisition
    // Closes the camera
    //
    // Returns:
    //  An API status code
    //
    //VmbErrorType        StopContinuousImageAcquisition();

    //
    // Gets all cameras known to Vimba
    //
    // Returns:
    //  A vector of camera shared pointers
    //
    CameraPtrVector     GetCameraList() const;
    
    //
    // Translates Vimba error codes to readable error messages
    //
    // Parameters:
    //  [in]    eErr        The error code to be converted to string
    //
    // Returns:
    //  A descriptive string representation of the error code
    //
    std::string         ErrorCodeToMessage( VmbErrorType eErr ) const;
    
    //
    // Gets the version of the Vimba API
    //
    // Returns:
    //  The version as string
    //
    std::string         GetVersion() const;

	// Jim
	VmbErrorType ApiController::OpenCamera(std::string cameraID, const ProgramConfig& Config, IStopListener* stopListener);
	VmbErrorType ApiController::CloseCamera();
	VmbErrorType ApiController::GetOffsetX( VmbInt64_t & value);
	VmbErrorType ApiController::SetOffsetX( VmbInt64_t value);
	VmbErrorType ApiController::GetOffsetXFeature( AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetOffsetY( VmbInt64_t & value);
	VmbErrorType ApiController::SetOffsetY( VmbInt64_t value);
	VmbErrorType ApiController::GetOffsetYFeature (AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::getAndPrintPixelFormat();
	VmbErrorType ApiController::GetPixelFormat( PixelFormatEnum & value);
	int getCachedPixelFormat(){ return m_curr_pixel_format; };
	VmbErrorType ApiController::SetPixelFormat(std::string str);
	VmbErrorType ApiController::SetPixelFormat( PixelFormatEnum value);
	VmbErrorType ApiController::GetPixelFormatFeature( AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetWidth(VmbInt64_t & value);
	VmbErrorType ApiController::SetWidth(VmbInt64_t value);
	VmbErrorType ApiController::GetWidthFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetWidthMax(VmbInt64_t & value);
	VmbErrorType ApiController::GetWidthMaxFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetHeight(VmbInt64_t & value);
	VmbErrorType ApiController::SetHeight(VmbInt64_t value);
	VmbErrorType ApiController::GetHeightFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetHeightMax(VmbInt64_t & value);
	VmbErrorType ApiController::GetHeightMaxFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetAcquisitionMode(AcquisitionModeEnum & value);
	
	VmbErrorType ApiController::GetAcquisitionModeFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::getAndPrintAcquisitionMode();
	VmbErrorType ApiController::setPixelFormat(std::string name);
	VmbErrorType ApiController::releaseBuffer(void);
	VmbErrorType ApiController::onPrepareCapture(void);
	VmbErrorType ApiController::beforeChangeSize(bool& b_need_restore_capturing);
	VmbErrorType ApiController::afterChangeSize(bool b_need_restore_capturing);
	VmbErrorType ApiController::prepareToSetFeatureValue();
	VmbErrorType ApiController::afterSetFeatureValueDone();
	VmbErrorType ApiController::setImageSize(int w, int h);
	VmbErrorType ApiController::setOffset(int x, int y);
	VmbErrorType ApiController::setImgOffsetSize(int x, int y, int w, int h);
	bool ApiController::isCameraOpen(){ return b_camera_open; }
	VmbErrorType ApiController::registerEventListener();
	VmbErrorType ApiController::StartCapture();
	VmbErrorType ApiController::StopCapture();
	VmbErrorType ApiController::AbortCapture();
	VmbErrorType ApiController::setCameraBestResolution();
	VmbErrorType ApiController::loadCameraSetting(std::string settingPath);
	VmbErrorType ApiController::reloadCameraSetting();
	VmbErrorType ApiController::GetDeviceTemperature(double & value);
	VmbErrorType ApiController::GetDeviceTemperatureFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetStatFrameRate(double & value);
	VmbErrorType ApiController::GetStatFrameRateFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::setFeatureValue(std::string name, std::string value);
	VmbErrorType ApiController::GetExposureTimeAbs(double & value);
	VmbErrorType ApiController::GetExposureTimeAbsFeature(AVT::VmbAPI::FeaturePtr & feature);
	VmbErrorType ApiController::GetGevSCPSPacketSize(VmbInt64_t & value);
	VmbErrorType ApiController::SetGevSCPSPacketSize(VmbInt64_t value);
	VmbErrorType ApiController::GetGevSCPSPacketSizeFeature(AVT::VmbAPI::FeaturePtr & feature);
	void ApiController::setAndConfirmGevSCPSPacketSize();
	void ApiController::runSampleCodeAdjustPacketSize();
	// Jim
	void ApiController::setCameraSettingFolder(std::string folder){ m_camera_setting_folder = folder;};
	void ApiController::onUpadtePixelFormat(int pixelFormat);

	//IAcquisitionStartListener
	virtual void onFirstFrame() override;
	VmbErrorType ApiController::blockForStart(FeaturePtr& pFeat);

	VmbErrorType ApiController::releaseAllFeature();
	//VmbErrorType ApiController::registerCameraObserver();
	void ApiController::doUnplug();
	void ApiController::setEnablePreventCameraBug(bool b);
	void ApiController::preventCameraBug();
	static VmbErrorType ApiController::beforeChangeSizeThreadFunc(bool* b_need_restore_capturing, ApiController* me);
	void ApiController::ignoreSomeCloseProcedure();
	void ApiController::setVimbaCameraListener(VimbaCameraListener* listener);
	string ApiController::getCameraId();
	static void ApiController::enableGevSCPSPacketSize(bool b, string value);
	string ApiController::getModelPath();

  private:
	  bool ApiController::isStreamingAvailable(void);
	VmbErrorType ApiController::SetAcquisitionMode(AcquisitionModeEnum value);
	std::string ApiController::printCameraModel();
	VmbErrorType        PrepareCamera();
    VimbaSystem &       m_system;                   // A reference to our Vimba singleton
    CameraPtr           m_pCamera;                  // The currently streaming camera
    SP_DECL(FrameObserver) m_pFrameObserver;		// Every camera has its own frame observer
	// Jim
	FeaturePtr m_PixelFormatFeature;
	FeaturePtr m_OffsetXFeature;
	FeaturePtr m_OffsetYFeature;
	FeaturePtr m_WidthFeature;
	FeaturePtr m_WidthMaxFeature;
	FeaturePtr m_HeightFeature;
	FeaturePtr m_HeightMaxFeature;
	FeaturePtr m_AcquisitionModeFeature;
	FeaturePtr m_DeviceTemperatureFeature;
	FeaturePtr m_StatFrameRateFeature;
	FeaturePtr m_ExposureTimeAbsFeature;
	FeaturePtr m_GevSCPSPacketSizeFeature;

	bool				b_camera_open = false;
	// Jim
	std::string			m_class_name = "ApiController";
	bool				b_capturing = false;
	bool				m_b_need_restore_capturing = false;

	long long			m_capture_time_out = 200;
	bool				b_no_need_stop = false;
	std::string			m_camera_setting_folder;

	bool				b_first_open = true;
	//CameraObserver*     m_camObserver;
	VimbaCameraListener* m_vimba_camera_listener;

	int					m_curr_pixel_format = 0;
	int					m_bits = 8;

	bool				b_enable_prevent_camera_bug = false;

	chrono::steady_clock::time_point m_capture_startTime;
	double				m_exposureTimeAbs = 0;
	VmbInt64_t			m_curr_img_width, m_curr_img_height;

	chrono::steady_clock::time_point m_last_stopCapture_time = chrono::steady_clock::now();

	bool b_ignore_some_close_procedure = false;
	string last_open_camera_id;

	static bool b_set_GevSCPSPacketSize;
	static string m_GevSCPSPacketSize_value;
};

}}} // namespace AVT::VmbAPI::Examples

#endif
