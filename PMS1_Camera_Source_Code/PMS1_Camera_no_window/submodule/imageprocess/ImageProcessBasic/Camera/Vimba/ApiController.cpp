/*=============================================================================
  Copyright (C) 2013 - 2016 Allied Vision Technologies.  All Rights Reserved.

  Redistribution of this file, in original or modified form, without
  prior written consent of Allied Vision Technologies is prohibited.

-------------------------------------------------------------------------------

  File:        ApiController.cpp

  Description: Implementation file for the ApiController helper class that
               demonstrates how to implement an asynchronous, continuous image
               acquisition with VimbaCPP.

-------------------------------------------------------------------------------

  THIS SOFTWARE IS PROVIDED BY THE AUTHOR "AS IS" AND ANY EXPRESS OR IMPLIED
  WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF TITLE,
  NON-INFRINGEMENT, MERCHANTABILITY AND FITNESS FOR A PARTICULAR  PURPOSE ARE
  DISCLAIMED.  IN NO EVENT SHALL THE AUTHOR BE LIABLE FOR ANY DIRECT,
  INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
  (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
  LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED
  AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR
  TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
  OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.

=============================================================================*/
#include <sstream>
#include <iostream>
#include <sys/stat.h>
#include <future>

#include "ApiController.h"
#include "Common/StreamSystemInfo.h"
#include "Common/ErrorCodeToMessage.h"
#include "log_init.h"
//#include "EventObserver.h"

namespace AVT {
namespace VmbAPI {
namespace Examples {

#define NUM_FRAMES 3

bool ApiController::b_set_GevSCPSPacketSize = false;
string ApiController::m_GevSCPSPacketSize_value = "0";

ApiController::ApiController()
    // Get a reference to the Vimba singleton
    : m_system ( VimbaSystem::GetInstance() )
{}

ApiController::~ApiController()
{
	LOG_TRACE(m_class_name, "Destroyed");
}

//
// Translates Vimba error codes to readable error messages
//
// Parameters:
//  [in]    eErr        The error code to be converted to string
//
// Returns:
//  A descriptive string representation of the error code
//
std::string ApiController::ErrorCodeToMessage( VmbErrorType eErr ) const
{
    return AVT::VmbAPI::Examples::ErrorCodeToMessage( eErr );
}

//
// Starts the Vimba API and loads all transport layers
//
// Returns:
//  An API status code
//
//VmbErrorType ApiController::StartUp()
//{
//    return m_system.Startup();
//}

//
// Shuts down the API
//
//VmbErrorType ApiController::ShutDown()
//{
//    // Release Vimba
//    return m_system.Shutdown();
//}

//VmbErrorType ApiController::registerEventListener(){
//	VmbErrorType res;
//	EventObserver* observer = new EventObserver();
//	IFeatureObserverPtr observerPtr(observer);
//	FeaturePtr pFeature;
//	res = m_pCamera->GetFeatureByName("EventAcquisitionStart", pFeature);
//	res = pFeature->RegisterObserver(observerPtr);
//
//	res = m_pCamera->GetFeatureByName("EventAcquisitionEnd", pFeature);
//	res = pFeature->RegisterObserver(observerPtr);
//
//	res = m_pCamera->GetFeatureByName("EventAcquisitionRecordTrigger", pFeature);
//	res = pFeature->RegisterObserver(observerPtr);
//
//	res = m_pCamera->GetFeatureByName("EventError", pFeature);
//	res = pFeature->RegisterObserver(observerPtr);
//
//	res = m_pCamera->GetFeatureByName("EventFrameTrigger", pFeature);
//	res = pFeature->RegisterObserver(observerPtr);
//
//	res = m_pCamera->GetFeatureByName("EventFrameTriggerReady", pFeature);
//	res = pFeature->RegisterObserver(observerPtr);
//	return res;
//}

static string getPureModelName(std::string modelName){
	/*stringstream ss(modalName);
	string tmp;
	ss >> tmp;
	ss >> tmp;
	ss.clear();
	ss.str("");*/
	std::size_t found = modelName.find_last_of(" ");
	return modelName.substr(6, found-6);
}

static inline bool isFileExists(const std::string& name) {
	struct stat buffer;
	return (stat(name.c_str(), &buffer) == 0);
}

std::string ApiController::printCameraModel(){
	std::string tmp;
	m_pCamera->GetModel(tmp);
	LOG_TRACE(m_class_name, "Camera: %s", tmp.c_str());
	return tmp;
}

string ApiController::getModelPath(){
	//Jim(20180814):判斷是否有專用的modal檔
	string fullModelName = printCameraModel();
	std::string settingPath = m_camera_setting_folder + fullModelName + "_SETUP.xml";
	if (!isFileExists(settingPath))
		settingPath = m_camera_setting_folder + getPureModelName(fullModelName) + "_SETUP.xml";
	return settingPath;
}

VmbErrorType ApiController::reloadCameraSetting(){
	return loadCameraSetting(getModelPath());
}

//Jim: 讀取參數檔失敗會造成整個初始程序失敗
VmbErrorType ApiController::loadCameraSetting(std::string settingPath){
	VmbErrorType res = VmbErrorSuccess;
	if (isFileExists(settingPath)){
		res = m_pCamera->LoadCameraSettings(settingPath);
		if (VmbErrorSuccess == res)
			LOG_TRACE(m_class_name, "Successfully loaded device settings from %s", settingPath.c_str());
		else
			LOG_ERROR(m_class_name, "Fail to load settings from file! %s", ErrorCodeToMessage(res).c_str());
		//remember PixelFormat
		PixelFormatEnum currPixelFormat;
		VmbErrorType loadRet = GetPixelFormat(currPixelFormat);
		if (loadRet == VmbErrorSuccess){
			LOG_TRACE(m_class_name, "loadCameraSetting and remember PixelFormat %d", currPixelFormat);
			onUpadtePixelFormat(currPixelFormat);
		}
		//load exposureTimeAbs, width, height
		loadRet = GetExposureTimeAbs(m_exposureTimeAbs);
		if (loadRet == VmbErrorSuccess){
			m_capture_time_out = (m_exposureTimeAbs / 1000) + 200;
			LOG_TRACE(m_class_name, "load exposureTimeAbs: %f m_capture_time_out: %d", m_exposureTimeAbs, m_capture_time_out);
		}else{
			LOG_ERROR(m_class_name, "load exposureTimeAbs fail!");
		}
		loadRet = GetWidth(m_curr_img_width);
		if (loadRet == VmbErrorSuccess){
			LOG_TRACE(m_class_name, "load width: %d ", m_curr_img_width);
		}else{
			LOG_ERROR(m_class_name, "load width fail!");
		}
		loadRet = GetHeight(m_curr_img_height);
		if (loadRet == VmbErrorSuccess){
			LOG_TRACE(m_class_name, "load height: %d ", m_curr_img_height);
		}else{
			LOG_ERROR(m_class_name, "load height fail!");
		}
		
	}
	else {
		LOG_ERROR(m_class_name, "Camera setting file dosen't exist at %s", settingPath.c_str());
	}
	return res;
}

// Opens the given camera
// Sets the maximum possible Ethernet packet size
// Adjusts the image format
VmbErrorType ApiController::OpenCamera(std::string cameraID, const ProgramConfig& Config, IStopListener* stopListener){
	VmbErrorType res = m_system.OpenCameraByID(cameraID.c_str(), VmbAccessModeFull, m_pCamera);
	if (VmbErrorSuccess == res){
		LOG_INFO(m_class_name, "Open camera");

		if (b_first_open){
			loadCameraSetting(getModelPath());
			runSampleCodeAdjustPacketSize();
			//Jim(20180813): 嘗試解決通訊不良問題
			setAndConfirmGevSCPSPacketSize();
			getAndPrintPixelFormat();
		}

		// register to camera observer list
		last_open_camera_id = cameraID;
		//m_vimba_camera_listener->setID(cameraID);
		
		b_camera_open = true;

		//another way
		SP_SET(m_pFrameObserver, new FrameObserver(m_pCamera, Config.getFrameInfos(), Config.getColorProcessing(), stopListener, this));
		res = onPrepareCapture();
		//debug register event listener
		//registerEventListener();

		if (VmbErrorSuccess != res) {
			// If anything fails after opening the camera we close it
			m_pCamera->Close();
			b_camera_open = false;
		}
		b_first_open = false;
	} else {
		LOG_ERROR(m_class_name, "OpenCamera Fail! err:%s", ErrorCodeToMessage(res).c_str());
	}
	return res;
}

VmbErrorType ApiController::CloseCamera(){
	VmbErrorType res;
	if (b_camera_open){
		try{
			if (!b_ignore_some_close_procedure){
				releaseBuffer();
				res = m_pCamera->Close(); 
				LOG_INFO(m_class_name, "Close camera");
			} else {
				res = VmbErrorSuccess;
				LOG_INFO(m_class_name, "Ignore release buffer and close camera");
			}
			
			b_camera_open = false;
			releaseAllFeature();
		}
		catch (exception& e){
			LOG_ERROR(m_class_name, "CloseCamera Exception! err:%s", e.what());
		}
		last_open_camera_id = "";
	}
	return res;
}

VmbErrorType ApiController::releaseAllFeature(){
	m_PixelFormatFeature.reset();
	m_OffsetXFeature.reset();
	m_OffsetYFeature.reset();
	m_WidthFeature.reset();
	m_WidthMaxFeature.reset();
	m_HeightFeature.reset();
	m_HeightMaxFeature.reset();
	m_AcquisitionModeFeature.reset();
	m_DeviceTemperatureFeature.reset();
	m_StatFrameRateFeature.reset();
	m_ExposureTimeAbsFeature.reset();
	m_GevSCPSPacketSizeFeature.reset();
	return VmbErrorSuccess;
}

void ApiController::runSampleCodeAdjustPacketSize(){
	// Set the GeV packet size to the highest possible value
	// (In this example we do not test whether this cam actually is a GigE cam)
	FeaturePtr pCommandFeature;
	if (VmbErrorSuccess == m_pCamera->GetFeatureByName("GVSPAdjustPacketSize", pCommandFeature)){

		if (VmbErrorSuccess == pCommandFeature->RunCommand()){

			bool bIsCommandDone = false;
			do {
				if (VmbErrorSuccess != pCommandFeature->IsCommandDone(bIsCommandDone)){
					break;
				}
			} while (false == bIsCommandDone);
		}
	}
}

void ApiController::setAndConfirmGevSCPSPacketSize(){
	VmbInt64_t value;
	GetGevSCPSPacketSize(value);
	LOG_INFO(m_class_name, "GevSCPSPacketSize: %d", value);
	if (b_set_GevSCPSPacketSize) {
		setFeatureValue("GevSCPSPacketSize", m_GevSCPSPacketSize_value);
		GetGevSCPSPacketSize(value);
		LOG_INFO(m_class_name, "GevSCPSPacketSize: %d", value);
	}
}

/**setting a feature to maximum value that is a multiple of 2*/
VmbErrorType SetIntFeatureValueModulo2( const CameraPtr &pCamera, const char* const& Name )
{
    VmbErrorType    result;
    FeaturePtr      feature;
    VmbInt64_t      value_min,value_max;
    result = SP_ACCESS( pCamera )->GetFeatureByName( Name, feature );
    if( VmbErrorSuccess != result )
    {
        return result;
    }
    result = SP_ACCESS( feature )->GetRange( value_min, value_max );
    if( VmbErrorSuccess != result )
    {
        return result;
    }
    value_max =( value_max>>1 )<<1;
    result = SP_ACCESS( feature )->SetValue ( value_max );
    return result;
}
/**prepare camera so that the delivered image will not fail in image transform*/
//VmbErrorType ApiController::PrepareCamera()
//{
//	VmbErrorType result = VmbErrorSuccess;
    //result = SetIntFeatureValueModulo2( m_pCamera, "Width" );
    //if( VmbErrorSuccess != result )
    //{
    //    return result;
    //}
    //result = SetIntFeatureValueModulo2( m_pCamera, "Height" );
    //if( VmbErrorSuccess != result )
    //{
    //    return result;
    //}

	//Jim: 讀取
	//getAndPrintPixelFormat();
	//設定
	//SetAcquisitionMode( AcquisitionMode_Continuous );
	//SetPixelFormat( PixelFormat_Mono14 );
	//SetOffsetX( 0 );
	//SetOffsetY( 0 );
	
//    return result;
//}

VmbErrorType ApiController::setCameraBestResolution(){
	bool b_need_restore_capturing = false;

	VmbErrorType res = beforeChangeSize(b_need_restore_capturing);
	if (res != VmbErrorSuccess) return res;
	res = SetIntFeatureValueModulo2(m_pCamera, "Width");
	if (res != VmbErrorSuccess) return res;
	res = SetIntFeatureValueModulo2(m_pCamera, "Height");
	if (res != VmbErrorSuccess) return res;
	//res = SetPixelFormat(PixelFormat_Mono14);
	//if (res != VmbErrorSuccess) return res;
	res = SetOffsetX(0);
	if (res != VmbErrorSuccess) return res;
	res = SetOffsetY(0);
	if (res != VmbErrorSuccess) return res;
	res = afterChangeSize(b_need_restore_capturing);
	return res;
}

VmbErrorType ApiController::GetOffsetX(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetOffsetXFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::SetOffsetX(VmbInt64_t value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetOffsetXFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);
	return result;
}
VmbErrorType ApiController::GetOffsetXFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_OffsetXFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("OffsetX", m_OffsetXFeature);
		if (result != VmbErrorSuccess)
		{
			m_OffsetXFeature.reset();
			return result;
		}
	}
	feature = m_OffsetXFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetOffsetY(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetOffsetYFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::SetOffsetY(VmbInt64_t value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetOffsetYFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);
	return result;
}
VmbErrorType ApiController::GetOffsetYFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_OffsetYFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("OffsetY", m_OffsetYFeature);
		if (result != VmbErrorSuccess)
		{
			m_OffsetYFeature.reset();
			return result;
		}
	}
	feature = m_OffsetYFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetGevSCPSPacketSize(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetGevSCPSPacketSizeFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::SetGevSCPSPacketSize(VmbInt64_t value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetGevSCPSPacketSizeFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);
	return result;
}

VmbErrorType ApiController::GetGevSCPSPacketSizeFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_GevSCPSPacketSizeFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("GevSCPSPacketSize", m_GevSCPSPacketSizeFeature);
		if (result != VmbErrorSuccess)
		{
			m_GevSCPSPacketSizeFeature.reset();
			return result;
		}
	}
	feature = m_GevSCPSPacketSizeFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::getAndPrintPixelFormat(){
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetPixelFormatFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	VmbInt64_t nValue;
	std::string sValue;
	result = pFeature->GetValue(nValue);
	result = pFeature->GetValue(sValue);
	//m_current_pixel_mode = (PixelFormatEnum)nValue;

	std::cout << "Current pixel format:" << sValue << std::endl;

	//Jim: 顯示可用的列舉
	std::cout << "==== Availalble type ====" << std::endl;
	EnumEntryVector entries;
	pFeature->GetEntries(entries);
	for (auto const& entry : entries){
		VmbInt64_t value;
		entry.GetValue(value);
		bool available;
		pFeature->IsValueAvailable(value, available);
		if (available) {
			std::string name;
			entry.GetName(name);
			std::cout << "[" << value << "] " << name << std::endl;
		}
	}
	std::cout << "=========================" << std::endl;
	return result;
}

VmbErrorType ApiController::GetPixelFormat(PixelFormatEnum & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetPixelFormatFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	VmbInt64_t nValue;
	result = pFeature->GetValue(nValue);
	value = (PixelFormatEnum)nValue;
	//m_current_pixel_mode = (PixelFormatEnum)nValue;
	return result;
}

VmbErrorType ApiController::SetPixelFormat(std::string str)
{
	if (str.compare("Mono8") == 0)
		return SetPixelFormat(PixelFormat_Mono8);
	else if (str.compare("Mono12") == 0)
		return SetPixelFormat(PixelFormat_Mono12);
	else if (str.compare("Mono12Packed") == 0)
		return SetPixelFormat(PixelFormat_Mono12Packed);
	else if (str.compare("Mono14") == 0)
		return SetPixelFormat(PixelFormat_Mono14);
	return VmbErrorNotSupported;
}

VmbErrorType ApiController::SetPixelFormat(PixelFormatEnum value)
{
	//if (m_current_pixel_mode == value) return VmbErrorSuccess;
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetPixelFormatFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);

	if (result == VmbErrorSuccess){
		LOG_TRACE(m_class_name, "SetPixelFormat remember PixelFormat %d", value);
		onUpadtePixelFormat(value);
	}
	//m_current_pixel_mode = value;
	return result;
}

VmbErrorType ApiController::GetPixelFormatFeature( AVT::VmbAPI::FeaturePtr & feature )
{
	if (m_PixelFormatFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("PixelFormat", m_PixelFormatFeature);
		if (result != VmbErrorSuccess)
		{
			m_PixelFormatFeature.reset();
			return result;
		}
	}
	feature = m_PixelFormatFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetWidth(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetWidthFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::SetWidth(VmbInt64_t value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetWidthFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);
	if (result == VmbErrorSuccess){
		m_curr_img_width = value;
		LOG_TRACE(m_class_name, "m_curr_img_width: %d \n", m_curr_img_width);
	}
	return result;
}
VmbErrorType ApiController::GetWidthFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_WidthFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("Width", m_WidthFeature);
		if (result != VmbErrorSuccess)
		{
			m_WidthFeature.reset();
			return result;
		}
	}
	feature = m_WidthFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetWidthMax(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetWidthMaxFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::GetWidthMaxFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_WidthMaxFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("WidthMax", m_WidthMaxFeature);
		if (result != VmbErrorSuccess)
		{
			m_WidthMaxFeature.reset();
			return result;
		}
	}
	feature = m_WidthMaxFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetHeight(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetHeightFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::SetHeight(VmbInt64_t value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetHeightFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);
	if (result == VmbErrorSuccess){
		m_curr_img_height = value;
		LOG_TRACE(m_class_name, "m_curr_img_height: %d \n", m_curr_img_height);
	}
	return result;
}
VmbErrorType ApiController::GetHeightFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_HeightFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("Height", m_HeightFeature);
		if (result != VmbErrorSuccess)
		{
			m_HeightFeature.reset();
			return result;
		}
	}
	feature = m_HeightFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetHeightMax(VmbInt64_t & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetHeightMaxFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::GetHeightMaxFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_HeightMaxFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("HeightMax", m_HeightMaxFeature);
		if (result != VmbErrorSuccess)
		{
			m_HeightMaxFeature.reset();
			return result;
		}
	}
	feature = m_HeightMaxFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::getAndPrintAcquisitionMode(){
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetAcquisitionModeFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	std::string sValue;
	result = pFeature->GetValue(sValue);
	LOG_TRACE(m_class_name, "AcquisitionMode:%s", sValue);

	VmbInt64_t nValue;
	result = pFeature->GetValue(nValue);
	//m_current_acqusition_mode = (AcquisitionModeEnum)nValue;
	return result;
}
VmbErrorType ApiController::GetAcquisitionMode(AcquisitionModeEnum & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetAcquisitionModeFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	VmbInt64_t nValue;
	result = pFeature->GetValue(nValue);
	value = (AcquisitionModeEnum)nValue;
	//m_current_acqusition_mode = (AcquisitionModeEnum)nValue;
	return result;
}
VmbErrorType ApiController::SetAcquisitionMode(AcquisitionModeEnum value)
{
	//if (m_current_acqusition_mode == value) return VmbErrorSuccess;

	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetAcquisitionModeFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->SetValue(value);

	//m_current_acqusition_mode = value;
	return result;
}
VmbErrorType ApiController::GetAcquisitionModeFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_AcquisitionModeFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("AcquisitionMode", m_AcquisitionModeFeature);
		if (result != VmbErrorSuccess)
		{
			m_AcquisitionModeFeature.reset();
			return result;
		}
	}
	feature = m_AcquisitionModeFeature;
	return VmbErrorSuccess;
}

// Category /DeviceStatus
VmbErrorType ApiController::GetDeviceTemperature(double & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetDeviceTemperatureFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::GetDeviceTemperatureFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_DeviceTemperatureFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("DeviceTemperature", m_DeviceTemperatureFeature);
		if (result != VmbErrorSuccess)
		{
			m_DeviceTemperatureFeature.reset();
			return result;
		}
	}
	feature = m_DeviceTemperatureFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::GetStatFrameRate(double & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetStatFrameRateFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}
VmbErrorType ApiController::GetStatFrameRateFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_StatFrameRateFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("StatFrameRate", m_StatFrameRateFeature);
		if (result != VmbErrorSuccess)
		{
			m_StatFrameRateFeature.reset();
			return result;
		}
	}
	feature = m_StatFrameRateFeature;
	return VmbErrorSuccess;
}

VmbErrorType ApiController::prepareToSetFeatureValue(){
	m_b_need_restore_capturing = false;
	return beforeChangeSize(m_b_need_restore_capturing);
}

VmbErrorType ApiController::afterSetFeatureValueDone(){
	return afterChangeSize(m_b_need_restore_capturing);
}

VmbErrorType ApiController::setFeatureValue(std::string name, std::string value){
	
	FeaturePtr featurePtr;
	VmbErrorType result = SP_ACCESS(m_pCamera)->GetFeatureByName(name.c_str(), featurePtr);
	if (result != VmbErrorSuccess) return result;
		
	VmbFeatureDataType dataType;
	result  = featurePtr->GetDataType(dataType);
	if (result != VmbErrorSuccess) return result;
	try {
		switch (dataType){
		case VmbFeatureDataInt:
		{
			VmbInt64_t value_min, value_max;
			result = SP_ACCESS(featurePtr)->GetRange(value_min, value_max);
			LOG_TRACE(m_class_name, "range %d ~ %d", value_min, value_max);
			VmbInt64_t i_dec = _strtoi64(value.c_str(), NULL, 10);
			if (i_dec >= value_min && i_dec <= value_max){
				result = featurePtr->SetValue(i_dec);	
				if (result == VmbErrorSuccess){
					if (name.compare("Width") == 0){
						m_curr_img_width = i_dec;
						LOG_TRACE(m_class_name, "m_curr_img_width: %d \n", m_curr_img_width);
					}
					else if (name.compare("Height") == 0){
						m_curr_img_height = i_dec;
						LOG_TRACE(m_class_name, "m_curr_img_height: %d \n", m_curr_img_height);
					}
				}
				else{
					LOG_ERROR(m_class_name, "fail to set value! reason: %s", ErrorCodeToMessage(result).c_str());
				}
			}
			else{
				LOG_ERROR(m_class_name, "fail to set value %d in range %d ~ %d ", i_dec, value_min, value_max);
				return VmbErrorBadParameter;
			}
		}
		break;
		case VmbFeatureDataFloat:
		{
			double value_min, value_max;
			result = SP_ACCESS(featurePtr)->GetRange(value_min, value_max);
			LOG_TRACE(m_class_name, "range %f ~ %f", value_min, value_max);
			double d_dec = std::stod(value);
			if (d_dec >= value_min && d_dec <= value_max){
				result = featurePtr->SetValue(d_dec);
				if (result == VmbErrorSuccess){
					if (name.compare("ExposureTimeAbs") == 0){
						m_capture_time_out = (d_dec / 1000) + 200;
						m_exposureTimeAbs = d_dec;
						LOG_TRACE(m_class_name, "set m_capture_time_out: %d \n", m_capture_time_out);
					}
				}
				else{
					LOG_ERROR(m_class_name, "fail to set value! reason: %s", ErrorCodeToMessage(result).c_str());
				}
			}
			else{
				LOG_ERROR(m_class_name, "fail to set value %f in range %f ~ %f ", d_dec, value_min, value_max);
				return VmbErrorBadParameter;
			}
		}
		break;
		case VmbFeatureDataEnum:
		{
			int i_dec = std::stoi(value);
			//測試是否有辨法設定
			bool available;
			featurePtr->IsValueAvailable(i_dec, available); 
			LOG_TRACE(m_class_name, "isAvailable %d", available);
			if (available)
				result = featurePtr->SetValue(i_dec);
			else
				return VmbErrorBadParameter;

			//remember pixelFormat
			if (result == VmbErrorSuccess){
				if (name.compare("PixelFormat") == 0){
					LOG_TRACE(m_class_name, "remember PixelFomrat is %d", i_dec);
					onUpadtePixelFormat(i_dec);
				}
			}
		}
		break;
		case VmbFeatureDataString:
			result = featurePtr->SetValue(value.c_str());
			break;
		case VmbFeatureDataBool:
			if (value.compare("true") == 0)
				result = featurePtr->SetValue(true);
			else
				result = featurePtr->SetValue(false);
			break;
		default:
			return VmbErrorBadParameter;
		}
	}
	catch (const std::exception& e){
		LOG_ERROR(m_class_name, e.what());
		return VmbErrorBadParameter;
	}

	return result;
}

void ApiController::preventCameraBug(){
	int timeout = 1000;
	UINT64 elapsedTime = chrono::duration_cast<chrono::milliseconds>(chrono::steady_clock::now() - m_last_stopCapture_time).count();
	if (elapsedTime < timeout){
		int sleepTime = timeout - elapsedTime;
		LOG_TRACE(m_class_name, "sleep %d", sleepTime);
		if (sleepTime > timeout)
			sleepTime = timeout;
		if (sleepTime < 0)
			sleepTime = 0;
		Sleep(sleepTime);
	}
}


VmbErrorType ApiController::beforeChangeSize(bool& b_need_restore_capturing){
	
	std::future<VmbErrorType> future = std::async(
		beforeChangeSizeThreadFunc, 
		&b_need_restore_capturing, 
		this);

	LOG_TRACE(m_class_name, "waiting...");
	std::future_status status;
	//do {
		status = future.wait_for(std::chrono::seconds(3));
		LOG_TRACE(m_class_name, "m_b_need_restore_capturing:%d", m_b_need_restore_capturing);
		if (status == std::future_status::deferred) {
			LOG_TRACE(m_class_name, "deferred");
			return VmbErrorTimeout;
		}
		else if (status == std::future_status::timeout) {
			LOG_TRACE(m_class_name, "timeout");
			return VmbErrorTimeout;
		}
		else if (status == std::future_status::ready) {
			LOG_TRACE(m_class_name, "ready!");
			return future.get();
		}
	//} while (status != std::future_status::ready);
	return VmbErrorOther;
}

VmbErrorType ApiController::beforeChangeSizeThreadFunc(bool* b_need_restore_capturing, ApiController* me){
	VmbErrorType err = VmbErrorSuccess;
	if (me->b_capturing){
		err = me->StopCapture();
		//Sleep(1000);
		if (err != VmbErrorSuccess) return err;
		*b_need_restore_capturing = true;
	}
	else
		*b_need_restore_capturing = false;
	if (me->b_enable_prevent_camera_bug)
		me->preventCameraBug();
	LOG_TRACE(me->m_class_name, "start releaseBuffer");
	err = me->releaseBuffer();
	LOG_TRACE(me->m_class_name, "beforeChangeSize leave");
	return err;
}

VmbErrorType ApiController::afterChangeSize(bool b_need_restore_capturing){
	//Sleep(1000);
	LOG_TRACE(m_class_name, "afterChangeSize enter");
	VmbErrorType err = VmbErrorSuccess;
	err = onPrepareCapture();
	if (err != VmbErrorSuccess) return err;
	if (b_need_restore_capturing){
		//Sleep(1000);
		err = StartCapture();
		if (err != VmbErrorSuccess){
			LOG_ERROR(m_class_name, "StartCapture fail!!");
		}
	}
	LOG_TRACE(m_class_name, "afterChangeSize leave %s", AVT::VmbAPI::Examples::ErrorCodeToMessage(err).c_str());
	return err;
}

VmbErrorType ApiController::setImageSize(int w, int h){
	bool b_need_restore_capturing = false;

	VmbErrorType err = beforeChangeSize(b_need_restore_capturing);
	if (err != VmbErrorSuccess) return err;
	err = SetWidth(w);
	if (err != VmbErrorSuccess) return err;
	err = SetHeight(h);
	if (err != VmbErrorSuccess) return err;
	afterChangeSize(b_need_restore_capturing);

	return err;
}

VmbErrorType ApiController::setOffset(int x, int y){
	bool b_need_restore_capturing = false;

	VmbErrorType err = beforeChangeSize(b_need_restore_capturing);
	if (err != VmbErrorSuccess) return err;
	err = SetOffsetX(x);
	if (err != VmbErrorSuccess) return err;
	err = SetOffsetY(y);
	if (err != VmbErrorSuccess) return err;

	afterChangeSize(b_need_restore_capturing);
	return err;
}

VmbErrorType ApiController::setImgOffsetSize(int x, int y, int w, int h){
	bool b_need_restore_capturing = false;

	VmbErrorType err = beforeChangeSize(b_need_restore_capturing);
	if (err != VmbErrorSuccess) return err;
	err = SetOffsetX(x);
	if (err != VmbErrorSuccess) return err;
	err = SetOffsetY(y);
	if (err != VmbErrorSuccess) return err;
	err = SetWidth(w);
	if (err != VmbErrorSuccess) return err;
	err = SetHeight(h);
	if (err != VmbErrorSuccess) return err;

	afterChangeSize(b_need_restore_capturing);
	return err;
}

VmbErrorType ApiController::setPixelFormat(std::string name){
	bool b_need_restore_capturing = false;

	VmbErrorType err = beforeChangeSize(b_need_restore_capturing);
	if (err != VmbErrorSuccess) return err;
	err = SetPixelFormat(name);
	if (err == VmbErrorNotSupported){
		LOG_TRACE(m_class_name, "Not supported!");
	}
	afterChangeSize(b_need_restore_capturing);
	return err;
}

VmbErrorType ApiController::GetExposureTimeAbs(double & value)
{
	VmbErrorType result;
	AVT::VmbAPI::FeaturePtr pFeature;
	result = GetExposureTimeAbsFeature(pFeature);
	if (result != VmbErrorSuccess)
		return result;
	result = pFeature->GetValue(value);
	return result;
}

VmbErrorType ApiController::GetExposureTimeAbsFeature(AVT::VmbAPI::FeaturePtr & feature)
{
	if (m_ExposureTimeAbsFeature.get() == NULL)
	{
		VmbErrorType result;
		result = SP_ACCESS(m_pCamera)->GetFeatureByName("ExposureTimeAbs", m_ExposureTimeAbsFeature);
		if (result != VmbErrorSuccess)
		{
			m_ExposureTimeAbsFeature.reset();
			return result;
		}
	}
	feature = m_ExposureTimeAbsFeature;
	return VmbErrorSuccess;
}



// Sets up the observer that will be notified on every incoming frame
// Calls the API convenience function to start image acquisition
// Closes the camera in case of failure
//
// Parameters:
//  [in]    Config      A configuration struct including the camera ID and other settings
//
// Returns:
//  An API status code
//VmbErrorType ApiController::StartContinuousImageAcquisition(const ProgramConfig& Config, IStopListener* stopListener)
//{
//	// Create a frame observer for this camera (This will be wrapped in a shared_ptr so we don't delete it)
//	m_pFrameObserver = new FrameObserver(m_pCamera, Config.getFrameInfos(), Config.getColorProcessing(), stopListener);
//	
//	// Start streaming
//	VmbErrorType res = m_pCamera->StartContinuousImageAcquisition(NUM_FRAMES, IFrameObserverPtr(m_pFrameObserver));
//	return res;
//}

//
// Calls the API convenience function to stop image acquisition
// Closes the camera
//
// Returns:
//  An API status code
//
//VmbErrorType ApiController::StopContinuousImageAcquisition()
//{	
//	// Stop streaming
//	VmbErrorType err = m_pCamera->StopContinuousImageAcquisition();
//	m_pFrameObserver = NULL;
//	return  err;
//}

void ApiController::onUpadtePixelFormat(int pixelFormat){
	this->m_curr_pixel_format = pixelFormat;
	switch (pixelFormat){
	case PixelFormat_Mono8:
		m_bits = 8;
		break;
	case PixelFormat_Mono12:
	case PixelFormat_Mono14:
		m_bits = 16;
		break;
	}
}

void ApiController::onFirstFrame() {
	if (!b_first_frame){ 
		b_first_frame = true; 
		b_capturing = true;
		long long first_frameTime = chrono::duration_cast<chrono::milliseconds>(chrono::steady_clock::now() - m_capture_startTime).count();
		UINT64 totalBytes = m_bits * m_curr_img_width * m_curr_img_height;
		double escapteTime = (first_frameTime - (m_exposureTimeAbs / 1000.0) /*- 34*/);
		LOG_TRACE("TransmitTime", "escapeTime %.2f %.2f %d %d %d %d", escapteTime, m_exposureTimeAbs, m_curr_img_width, m_curr_img_height, m_bits, totalBytes);
		LOG_TRACE("TransmitTime", "MbitsPerSecond: %f ", (double)totalBytes / escapteTime * 1000 / 1024 / 1024);
	} 
}

VmbErrorType ApiController::blockForStart(FeaturePtr& pFeat){
	startWaitFirstFrame();
	chrono::steady_clock::time_point startTime = chrono::steady_clock::now();
	m_capture_startTime = startTime;
	std::chrono::steady_clock::time_point startTimeTmp = startTime;
	while (!isFirstFrame()){
		Sleep(10);

		chrono::steady_clock::time_point currTime = chrono::steady_clock::now();
		long long elapsedTime1 = chrono::duration_cast<chrono::milliseconds>(currTime - startTimeTmp).count();
		if (elapsedTime1 > m_capture_time_out){
			VmbErrorType err = pFeat->RunCommand();
			LOG_TRACE(m_class_name, "Resend command! m_capture_timeout:%lld ret:%lld", 
				m_capture_time_out,
				elapsedTime1);
			if (err != VmbErrorSuccess) LOG_ERROR(m_class_name, "Resend AcquisitionStart failed");
			startTimeTmp = currTime;
		}
		long long elapsedTime2 = chrono::duration_cast<chrono::milliseconds>(currTime - startTime).count();
		if (elapsedTime2 > (m_capture_time_out * 5)){
			LOG_ERROR(m_class_name, "AcquisitionStart command TimeOut! (m_capture_time_out * 5):%lld ret:%lld", 
				(m_capture_time_out * 5),
				elapsedTime2);
			return VmbErrorTimeout;
		}
	}
	return VmbErrorSuccess;
}

//VmbErrorType ApiController::blockForStart(FeaturePtr& pFeat){
//
//	UINT64 startTime = TimeUtils::getSystime();
//	UINT64 startTimeTmp = startTime;
//	bool bIsCommandDone = false;
//	while (false == bIsCommandDone) {
//		Sleep(10);
//		pFeat->IsCommandDone(bIsCommandDone); //這個的結果先忽略，因為他根本沒有用
//			
//		UINT64 currTime = TimeUtils::getSystime();
//		if (currTime - startTimeTmp > m_capture_time_out){
//			pFeat->RunCommand();
//			startTimeTmp = currTime;
//			LOG_TRACE(m_class_name, "Resend command");
//		}
//		if (currTime - startTime > (m_capture_time_out * 5)){
//			LOG_ERROR(m_class_name, "AcquisitionStart command TimeOut");
//			return VmbErrorTimeout;
//		}
//	}
//
//	b_capturing = true;
//	return VmbErrorSuccess;
//}


VmbErrorType ApiController::StartCapture() {
	VmbErrorType err = VmbErrorSuccess;
	if (!b_capturing){
		FeaturePtr pFeat;
		err = m_pCamera->GetFeatureByName("AcquisitionStart", pFeat);
		if (err != VmbErrorSuccess) LOG_ERROR(m_class_name, "GetFeatureByName failed");
		err = pFeat->RunCommand();
		if (err != VmbErrorSuccess) LOG_ERROR(m_class_name, "AcquisitionStart failed");

		err = blockForStart(pFeat);
	}
	else{
		LOG_TRACE(m_class_name, "StartCapture already started! Do nothing!");
	}
	return  err;
}

VmbErrorType ApiController::StopCapture() {
	LOG_TRACE(m_class_name, "ApiController::StopCapture() enter");
	VmbErrorType err = VmbErrorSuccess;
	if (b_capturing){
		FeaturePtr pFeat;
		VmbErrorType err = m_pCamera->GetFeatureByName("AcquisitionStop", pFeat);
		err = pFeat->RunCommand();
		if (err == VmbErrorSuccess)
			b_capturing = false;
	}
	m_last_stopCapture_time = chrono::steady_clock::now();
	LOG_TRACE(m_class_name, "ApiController::StopCapture() leave");
	return  err;
}

VmbErrorType ApiController::AbortCapture() {
	LOG_TRACE(m_class_name, "ApiController::AbortCapture() enter");
	VmbErrorType err = VmbErrorSuccess;
	FeaturePtr pFeat;
	err = m_pCamera->GetFeatureByName("AcquisitionAbort", pFeat);
	err = pFeat->RunCommand();
	if (VmbErrorSuccess != err)
		LOG_TRACE(m_class_name, "AcquisitionAbort fail! %s", ErrorCodeToMessage(err).c_str());
	LOG_TRACE(m_class_name, "ApiController::AbortCapture() leave");
	return  err;
}

//
// Gets all cameras known to Vimba
//
// Returns:
//  A vector of camera shared pointers
//
CameraPtrVector ApiController::GetCameraList() const
{
    CameraPtrVector cameras;
    // Get all known cameras
    if ( VmbErrorSuccess == m_system.GetCameras( cameras ))
    {
        // And return them
        return cameras;
    }
    return CameraPtrVector();
}

//
// Gets the version of the Vimba API
//
// Returns:
//  The version as string
//
std::string ApiController::GetVersion() const
{
    std::ostringstream  os;
    os<<m_system;
    return os.str();
}

bool ApiController::isStreamingAvailable(void)
{
	AVT::VmbAPI::FeaturePtr pStreamIDFeature;
	m_pCamera->GetFeatureByName("StreamID", pStreamIDFeature);
	return (NULL == pStreamIDFeature) ? false : true;
}


//another way to capture image
VmbErrorType ApiController::releaseBuffer(void)
{
	m_pFrameObserver->Stopping();
	VmbErrorType error = m_pCamera->EndCapture();
	if (VmbErrorSuccess != error) {
		LOG_ERROR(m_class_name, "EndCapture fail! %s", ErrorCodeToMessage(error).c_str());
		return error;
	} else
		LOG_TRACE(m_class_name, "EndCapture success");

	error = m_pCamera->FlushQueue();
	if (VmbErrorSuccess != error){
		LOG_ERROR(m_class_name, "FlushQueue fail! %s", ErrorCodeToMessage(error).c_str());
		return error;
	} else
		LOG_TRACE(m_class_name, "FlushQueue success");

	error = m_pCamera->RevokeAllFrames();
	if (VmbErrorSuccess != error)
		LOG_ERROR(m_class_name, "RevokeAllFrames fail! %s", ErrorCodeToMessage(error).c_str());
	else
		LOG_TRACE(m_class_name, "RevokeAllFrames success");
	return error;
}

VmbErrorType ApiController::onPrepareCapture(void)
{
	FeaturePtr pFeature;
	VmbInt64_t nPayload = 0;
	std::vector <FramePtr> frames;
	VmbErrorType error = m_pCamera->GetFeatureByName("PayloadSize", pFeature);
	VmbUint32_t nCounter = 0;
	if (VmbErrorSuccess == error)
	{
		error = pFeature->GetValue(nPayload);
		if (VmbErrorSuccess == error)
		{
			frames.resize(NUM_FRAMES);

			bool bIsStreamingAvailable = isStreamingAvailable();

			if (bIsStreamingAvailable)
			{
				for (int i = 0; i < frames.size(); i++)
				{
					try
					{
						frames[i] = FramePtr(new Frame(nPayload));
						nCounter++;
					}
					catch (std::bad_alloc&)
					{
						std::cout << "std::bad_alloc exception" << std::endl;
						frames.resize((VmbInt64_t)(nCounter * 0.7));
						break;
					}
					m_pFrameObserver->Starting();
					error = frames[i]->RegisterObserver(m_pFrameObserver);
					if (VmbErrorSuccess != error)
					{
						LOG_ERROR(m_class_name, "RegisterObserver fail: %s", ErrorCodeToMessage(error).c_str());
						return error;
					}
				}

				for (int i = 0; i < frames.size(); i++)
				{
					error = m_pCamera->AnnounceFrame(frames[i]);
					if (VmbErrorSuccess != error)
					{
						LOG_ERROR(m_class_name, "AnnounceFrame %d fail: %s", i, ErrorCodeToMessage(error).c_str());
						return error;
					}
				}
			}

			if (VmbErrorSuccess == error)
			{
				error = m_pCamera->StartCapture();
				if (VmbErrorSuccess != error)
				{
					LOG_ERROR(m_class_name, "StartCapture fail: %s", ErrorCodeToMessage(error).c_str());
					return error;
				}
			}

			if (bIsStreamingAvailable)
			{
				for (int i = 0; i < frames.size(); i++)
				{
					error = m_pCamera->QueueFrame(frames[i]);
					if (VmbErrorSuccess != error)
					{
						LOG_ERROR(m_class_name, "QueueFrame fail: %s", ErrorCodeToMessage(error).c_str());
						return error;
					}
				}
			}
		}
		else
		{
			LOG_ERROR(m_class_name, " GetValue [PayloadSize] Failed!: %s", ErrorCodeToMessage(error).c_str());
			return error;
		}
	}
	else
	{
		LOG_ERROR(m_class_name, " GetFeatureByName [PayloadSize] Failed!", ErrorCodeToMessage(error).c_str());
		return error;
	}

	return error;
}

//VmbErrorType ApiController::registerCameraObserver(){
//	m_camObserver = new CameraObserver();
//	ICameraListObserverPtr pDeviceObs(m_camObserver);
//	
//	return m_system.RegisterCameraListObserver(pDeviceObs);
//}

void ApiController::doUnplug(){
	if (m_vimba_camera_listener)
		m_vimba_camera_listener->doUnplug();
}

void ApiController::setEnablePreventCameraBug(bool b){
	b_enable_prevent_camera_bug = b;
}

void ApiController::ignoreSomeCloseProcedure(){
	b_ignore_some_close_procedure = true;
}

void ApiController::setVimbaCameraListener(VimbaCameraListener* listener){
	LOG_TRACE(m_class_name, "setVimbaCameraListener");
	m_vimba_camera_listener = listener;
}

string ApiController::getCameraId(){
	return last_open_camera_id;
}

void ApiController::enableGevSCPSPacketSize(bool b, string value){
	b_set_GevSCPSPacketSize = b;
	m_GevSCPSPacketSize_value = value;
}

}}} // namespace AVT::VmbAPI::Examples
