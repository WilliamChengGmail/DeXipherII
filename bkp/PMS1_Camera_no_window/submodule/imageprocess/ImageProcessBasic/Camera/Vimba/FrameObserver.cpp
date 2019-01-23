
#include <iostream>
#include <iomanip>
#ifdef WIN32
#include <Windows.h>
#else
#include <time.h>
#endif //WIN32

#if _WIN64
#include <opencv2/opencv.hpp>
#include <opencv2/highgui.hpp>      //for imshow
#elif _WIN32
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>
#endif

#include "FrameObserver.h"
#include "Common/ErrorCodeToMessage.h"
#include "TransformImage.h"
#include "RecognitionUtils.h"
#include "log_init.h"

namespace AVT {
namespace VmbAPI {
namespace Examples {

//
// We pass the camera that will deliver the frames to the constructor
//
// Parameters:
//  [in]    pCamera             The camera the frame was queued at
//  [in]    eFrameInfos         Indicates how the frame will be displayed
//  [in]    eColorProcessing    Indicates how color processing is applied
//
	FrameObserver::FrameObserver(CameraPtr pCamera, FrameInfos eFrameInfos, ColorProcessing eColorProcessing, IStopListener* stopListener, IAcquisitionStartListener* startListener)
    : IFrameObserver( pCamera )
    , m_eFrameInfos( eFrameInfos )
    , m_eColorProcessing( eColorProcessing )
	, m_stopListener(stopListener)
	, m_startListener(startListener)
#ifdef WIN32
    ,   m_dFrequency( 0.0 )
#endif //WIN32
{
#ifdef WIN32
    LARGE_INTEGER nFrequency;
    QueryPerformanceFrequency( &nFrequency );
    m_dFrequency = (double)nFrequency.QuadPart;
#endif //WIN32
}

//
// Gets the current timestamp for interval measurement
//
double FrameObserver::GetTime()
{
    double dTime = 0.0;

#ifdef WIN32
    LARGE_INTEGER nCounter;
    QueryPerformanceCounter( &nCounter );
    dTime = ( (double)nCounter.QuadPart ) / m_dFrequency;
#else
    //clock_t nTime = times(NULL);
    //dTime = ((double)(nTime) * 10000.0) / ((double)CLOCKS_PER_SEC);
    struct timespec now;
    clock_gettime( CLOCK_REALTIME, &now );
    dTime = ( (double)now.tv_sec ) + ( (double)now.tv_nsec ) / 1000000000.0;
#endif //WIN32

    return dTime;
}

//
// Prints out frame parameters such as 
// - width
// - height
// - pixel format
//
// Parameters:
//  [in]    pFrame          The frame to work on
//
void PrintFrameInfo( const FramePtr &pFrame )
{
    std::cout<<" Size:";
    VmbUint32_t     nWidth = 0;
    VmbErrorType    res;
    res = pFrame->GetWidth(nWidth);
    if( VmbErrorSuccess == res )
    {
        std::cout<<nWidth;
    }
    else
    {
        std::cout<<"?";
    }

    std::cout<<"x";
    VmbUint32_t nHeight = 0;
    res = pFrame->GetHeight(nHeight);
    if( VmbErrorSuccess == res )
    {
        std::cout<< nHeight;
    }
    else
    {
        std::cout<<"?";
    }

    std::cout<<" Format:";
    VmbPixelFormatType ePixelFormat = VmbPixelFormatMono8;
    res = pFrame->GetPixelFormat( ePixelFormat );
    if( VmbErrorSuccess == res )
    {
        std::cout<<"0x"<<std::hex<<ePixelFormat<<std::dec;
    }
    else
    {
        std::cout<<"?";
    }
}

//
// Prints out frame status codes as readable status messages
//
// Parameters:
//  [in]    eFrameStatus    The error code to be converted and printed out
//
string getFrameStatus( VmbFrameStatusType eFrameStatus )
{
    switch( eFrameStatus )
    {
    case VmbFrameStatusComplete:
        return "Complete";
        break;

    case VmbFrameStatusIncomplete:
		return "Incomplete";
        break;

    case VmbFrameStatusTooSmall:
		return "Too small";
        break;

    case VmbFrameStatusInvalid:
		return "Invalid";
        break;

    default:
		return "unknown frame status";
        break;
    }
}

//
// Prints out details of a frame such as
// - ID
// - receive status
// - width, height, pixel format
// - current frames per second
//
// Parameters:
//  [in]    pFrame          The frame to work on
//
void FrameObserver::ShowFrameInfos( const FramePtr &pFrame ) 
{
    bool                bShowFrameInfos     = false;
    VmbUint64_t         nFrameID            = 0;
    bool                bFrameIDValid       = false;
    VmbFrameStatusType  eFrameStatus        = VmbFrameStatusComplete;
    bool                bFrameStatusValid   = false;
    VmbErrorType        res                 = VmbErrorSuccess;
    double              dFPS                = 0.0;
    bool                bFPSValid           = false;
    VmbUint64_t         nFramesMissing      = 0;
    if( FrameInfos_Show == m_eFrameInfos )
    {
        bShowFrameInfos = true;
    }

    res = pFrame->GetFrameID( nFrameID );
    if( VmbErrorSuccess == res )
    {
        bFrameIDValid = true;

        if( m_FrameID.IsValid() )
        {
            if( nFrameID != ( m_FrameID() + 1 ) )
            {
                nFramesMissing = nFrameID - m_FrameID() - 1;
                if( 1 == nFramesMissing )
                {
                    std::cout<<"1 missing frame detected\n";
                }
                else
                {
                    std::cout<<nFramesMissing<<"missing frames detected\n";
                }
            }
        }

        m_FrameID( nFrameID );
        double dFrameTime = GetTime();
        if(     ( m_FrameTime.IsValid() )
            &&  ( 0 == nFramesMissing ) )
        {
            double dTimeDiff = dFrameTime - m_FrameTime();
            if( dTimeDiff > 0.0 )
            {
                dFPS = 1.0 / dTimeDiff;
                bFPSValid = true;
            }
            else
            {
                bShowFrameInfos = true;
            }
        }

        m_FrameTime( dFrameTime );
    }
    else
    {
        bShowFrameInfos = true;
        m_FrameID.Invalidate();
        m_FrameTime.Invalidate();
    }

    res = pFrame->GetReceiveStatus( eFrameStatus );
    if( VmbErrorSuccess == res )
    {
        bFrameStatusValid = true;

        if( VmbFrameStatusComplete != eFrameStatus )
        {
            bShowFrameInfos = true;
        }
    }
    else
    {
        bShowFrameInfos = true;
    }
    if( bShowFrameInfos )
    {
        std::cout<<"Frame ID:";
        if( bFrameIDValid )
        {
            std::cout<<nFrameID;
        }
        else
        {
            std::cout<<"?";
        }

        std::cout<<" Status:";
        if( bFrameStatusValid )
        {
            std::cout << getFrameStatus( eFrameStatus);
        }
        else
        {
            std::cout<<"?";
        }
        PrintFrameInfo( pFrame );
        
        std::cout<<" FPS:";
        if( bFPSValid )
        {
            std::streamsize s = std::cout.precision();
            std::cout<<std::fixed<<std::setprecision(2)<<dFPS<<std::setprecision(s);
        }
        else
        {
            std::cout<<"?";
        }

        std::cout<<"\n";
    }
    else
    {
        std::cout<<".";
    }
}

static void printFormat(VmbPixelFormatType& vmbPixelFormatType){
	switch (vmbPixelFormatType){
		case VmbPixelFormatMono8:
			std::cout << "VmbPixelFormatMono8" << std::endl;
			break;
		case VmbPixelFormatMono10:
			std::cout << "VmbPixelFormatMono10" << std::endl;
			break;
		case VmbPixelFormatMono10p:
			std::cout << "VmbPixelFormatMono10p" << std::endl;
			break;
		case VmbPixelFormatMono12:
			std::cout << "VmbPixelFormatMono12" << std::endl;
			break;
		case VmbPixelFormatMono12Packed:
			std::cout << "VmbPixelFormatMono12Packed" << std::endl;
			break;
		case VmbPixelFormatMono12p:
			std::cout << "VmbPixelFormatMono12p" << std::endl;
			break;
		case VmbPixelFormatMono14:
			std::cout << "VmbPixelFormatMono14" << std::endl;
			break;
		case VmbPixelFormatMono16:
			std::cout << "VmbPixelFormatMono16" << std::endl;
			break;
	}
}

static bool convertImage(const FramePtr pFrame, cv::Mat& cvMat, VmbPixelFormatType pixelFormat){

	VmbUint32_t         bufferSize;
	const VmbUchar_t*   pBuffer(NULL);
	if (VmbErrorSuccess == pFrame->GetBufferSize(bufferSize)
		&& VmbErrorSuccess == pFrame->GetBuffer(pBuffer))
	{
		//printFormat(pixelFormat);
		if (pixelFormat == VmbPixelFormatMono8){
			memcpy(cvMat.data, pBuffer, bufferSize);
		}
		else if (pixelFormat == VmbPixelFormatMono12){
			memcpy(cvMat.data, pBuffer, bufferSize);
			//數值很小 如果要看的到的話
			//cvMat.convertTo(cvMat, CV_16UC1, 16); //不知道要不要乘
		}else if (pixelFormat == VmbPixelFormatMono14){
			memcpy(cvMat.data, pBuffer, bufferSize);
			//數值很小 如果要看的到的話
			//cvMat.convertTo(cvMat, CV_16UC1, 4); //不知道要不要乘
		}
		/*VmbImage srcImage;
		VmbImage dstImage;
		srcImage.Size = sizeof(srcImage);
		dstImage.Size = sizeof(dstImage);
		VmbSetImageInfoFromPixelFormat(frame.pixelFormat(), frame.width(), frame.height(), &srcImage);
		VmbSetImageInfoFromPixelFormat(VmbPixelFormatMono8, m_ConvertImage.cols, m_ConvertImage.rows, &dstImage);
		srcImage.Data = frame.data();
		dstImage.Data = cvMat.data;
		return VmbErrorSuccess == VmbImageTransform(&srcImage, &dstImage, NULL, 0);*/
		return true;
	}
	else
		return false;
}

//
// This is our callback routine that will be executed on every received frame.
// Triggered by the API.
//
// Parameters:
//  [in]    pFrame          The frame returned from the API
//
void FrameObserver::FrameReceived( const FramePtr pFrame )
{
	LOG_TRACE("FrameObserver", "FrameReceived in");

	mtx.lock();
	if (m_IsStopping){
		mtx.unlock();
		LOG_TRACE("FrameObserver", "FrameReceived is stoping out");
		return;
	}

	if(! SP_ISNULL( pFrame ) ){

        if( FrameInfos_Off != m_eFrameInfos ){
            ShowFrameInfos( pFrame);
        }
        VmbFrameStatusType status;
        VmbErrorType Result;
        Result = SP_ACCESS( pFrame)->GetReceiveStatus( status);
		m_startListener->onFirstFrame();//這個只是為了要檢查有沒有收到開始拍攝的命令，應該未完整的frame也可以算是收到了。
        if( VmbErrorSuccess == Result && VmbFrameStatusComplete == status){
			//Jim:
			VmbUint32_t         width;
			VmbUint32_t         height;
			VmbUint32_t			bufferSize;
			VmbPixelFormatType  pixelFormat;
			if (VmbErrorSuccess == pFrame->GetPixelFormat(pixelFormat)
				&& VmbErrorSuccess == pFrame->GetWidth(width)
				&& VmbErrorSuccess == pFrame->GetHeight(height)
				&& VmbErrorSuccess == pFrame->GetBufferSize(bufferSize)){
				//std::cout << width << "," << height << "," << bufferSize << "," << pixelFormat << std::endl;
				int cvType = CV_8UC1;
				if (pixelFormat == VmbPixelFormatMono8)
					cvType = CV_8UC1;
				else
					cvType = CV_16UC1;
				cv::Mat mat(height, width, cvType);
				convertImage(pFrame, mat, pixelFormat);

				m_stopListener->onFrame( mat );

				mat.release();
			}
			else{
				LOG_ERROR("FrameObserver", "what...");
			}
        } else {
			LOG_ERROR("FrameObserver", "frame %s", getFrameStatus(status).c_str());
        }
    } else {
        LOG_ERROR("FrameObserver", "frame pointer NULL");
    }

	VmbErrorType error = m_pCamera->QueueFrame(pFrame);
	if (VmbErrorSuccess != error)
		LOG_ERROR("FrameObserver", "QueueFrame fail: %s", ErrorCodeToMessage(error).c_str());
	mtx.unlock();

	LOG_TRACE("FrameObserver", "FrameReceived out");
}
}}} // namespace AVT::VmbAPI::Examples
