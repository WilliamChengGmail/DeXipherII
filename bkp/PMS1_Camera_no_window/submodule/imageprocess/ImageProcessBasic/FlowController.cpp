#include "FlowController.h"
#include "BufferedReceiver.h"
#include "BranchReceiver.h"
#include "CommandBuilder.h"

FlowController::FlowController()
{
	class_name = "FlowController";
	b_init = false;
	LOG_TRACE(class_name, "Constructor");
}

FlowController::~FlowController()
{
	clean();
	LOG_TRACE(class_name, "Destroyed");
}

void FlowController::createSubFolder()
{
	if (m_cp->getImageBackupEnable()) {
		//決定資料夾名稱
		string numString;
		SYSTEMTIME sys;
		GetLocalTime(&sys);
		CommandBuilder::getCurrentTimeString(&numString, &sys);
		ICapturer* iCapturer = this->getCapturer();
		if (iCapturer != NULL)
			iCapturer->setImageSubFolder(numString);
		m_imageSaver->createSubFolder(numString);
	}
}

CaptureErrorType FlowController::checkPicture(int num)
{
	if (!b_init) {
		LOG_ERROR(class_name, "未完成初始化 checkPicture 呼叫無效");
		return CaptureFail;
	}
	//產生子資料夾，一般是用來備份照片使用，
	//若是有嚴重時差，再移到外部改成照照片之前，先行呼叫
	createSubFolder();
	ICapturer* iCapturer = this->getCapturer();
	if (iCapturer != NULL)
		return iCapturer->startFrameCapture(num);
	else
		return CaptureFail;
}

CaptureErrorType FlowController::stopFrameCapture(){
	ICapturer* iCapturer = this->getCapturer();
	if (iCapturer != NULL)
		iCapturer->stopFrameCapture();
	return Success;
}

void FlowController::setFileReaderFolder(LPCTSTR folderPath)
{
	if (Type_FileReader == m_cp->getCapturerType()) {
		FileReader* fileReader = (FileReader*)getCapturer();
		if (fileReader != NULL)
			fileReader->setReadFolder(folderPath);
	}
}

void FlowController::setFileReadersubFolder(LPCTSTR subFolderPath)
{
	if (Type_FileReader == m_cp->getCapturerType()) {
		FileReader* fileReader = (FileReader*)getCapturer();
		if (fileReader != NULL)
			fileReader->setReadSubFolder(subFolderPath);
	}
}

void FlowController::setFileReaderImg(string imgName)
{
	if (Type_FileReader == m_cp->getCapturerType()) {
		FileReader* fileReader = (FileReader*)getCapturer();
		if (fileReader != NULL)
			fileReader->setReadImage(imgName);
	}
}

void FlowController::setFileReaderFinishedEvent(HANDLE* workDoneEvent)
{
	if (Type_FileReader == m_cp->getCapturerType()) {
		FileReader* fileReader = (FileReader*)getCapturer();
		if (fileReader != NULL)
			fileReader->setFileReaderFinishEvent(workDoneEvent);
	}
}

void FlowController::clean(){
	if (algorithmBuffer){
		algorithmBuffer->setReceiver(NULL);
		delete algorithmBuffer;
	}
	algorithmBuffer = NULL;
	if (saverBuffer)
		delete saverBuffer;
	saverBuffer = NULL;
	if (m_imageSaver)
		delete m_imageSaver;
	m_imageSaver = NULL;
	if (m_branchReceiver)
		delete m_branchReceiver;
	m_branchReceiver = NULL;

}

void FlowController::setCaptureChannel(ImageChannel channel){
	ICapturer* iCapturer = this->getCapturer();
	if (iCapturer != NULL){
		iCapturer->setImageChannel(channel);
	}
	LOG_TRACE(class_name, "setCaptureChannel %d", channel);
}

int FlowController::init(FlowControlConfig* cp)
{
	LOG_TRACE(class_name, "init");
	m_cp = cp;

	clean();
	//若是有備份需求，則輸入儲存位址
	if (m_cp->getImageBackupEnable()){
		m_imageSaver = new ImageSaver();
		m_imageSaver->setCaptureFolder(m_cp->backupPath);
		LOG_TRACE(class_name, "Image backup folder %s", m_cp->backupPath);
	}

	//若是要讀取已儲存的檔案，則使用此方法輸入檔案位址
	if (m_cp->getCapturerType() == Type_FileReader){
		setFileCapturer(new FileReader());
		setFileReaderFolder(m_cp->folderPath);
	}

	int ret = 0;
	
	//設定輸出顏色
	this->setCaptureChannel(m_cp->image_channel);
	//ICapturer* iCapturer = this->getCapturer();
	//if (iCapturer != NULL)
	//	iCapturer->setImageChannel(m_cp->image_channel);

	IReceiver* algorithmHead = NULL;

	//是否需要演算法
	if (m_cp->algo_enable) {
		algorithmHead = getAlgorithmHead();//計算者
		if (algorithmHead == NULL)
			m_cp->algo_enable = false;
	}
	if (m_cp->algo_enable) {
		switch (m_cp->getCapturerType()) {
		case Type_ImageCapturer:
			if (m_cp->b_need_buffer){
				algorithmBuffer = new BufferedReceiver();//延遲輸出者
				algorithmBuffer->setDelayConsume(m_cp->algo_delay_num);
				algorithmBuffer->setReceiver(algorithmHead);
				setPipelineHeadReceiver(algorithmBuffer);
			} else {
				setPipelineHeadReceiver(algorithmHead);
			}
			break;
		case Type_FileReader:
			setPipelineHeadReceiver(algorithmHead);
			break;
		}		
		setAutoStopCapture(true);
	}

	//是否要加入備份機制
	if (m_cp->getImageBackupEnable()){
		IReceiver* tmpReceiver = getPipelineHeadReceiver();//先記下iCapturer原本的receiver
		m_branchReceiver = new BranchReceiver();
		setPipelineHeadReceiver(m_branchReceiver);
		saverBuffer = new BufferedReceiver();
		saverBuffer->setDelayConsume(DELAY_START_BY_CALL);
		if (m_cp->algo_enable){
			m_branchReceiver->setReceiver(tmpReceiver);//把iCapturer原本的receiver接在後面
			m_branchReceiver->addBranch(saverBuffer);
			setAutoStopCapture(false);
		} else {
			LOG_TRACE(class_name, "Branch=>SaveBuffer");
			m_branchReceiver->setReceiver(saverBuffer);
			
		}
		LOG_TRACE(class_name, "SaveBuffer=>Saver");
		saverBuffer->setReceiver(m_imageSaver);
	} 

	b_init = true;
	LOG_TRACE(class_name, "init completed");
	return ret;
}