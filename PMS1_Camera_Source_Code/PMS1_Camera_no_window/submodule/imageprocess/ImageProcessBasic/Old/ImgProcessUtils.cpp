#include "ImgProcessUtils.h"

ImgProcessUtils::ImgProcessUtils()
{
	sprintf(CLASS_NAME, "%s", "ImgProc: ");
}

ImgProcessUtils::~ImgProcessUtils(){}

void ImgProcessUtils::digitImagePrepare(Mat* src, Mat* des)
{
	Mat binaryImg;
	Mat digit(*src, cv::Rect(0, 0, ROI_WIDTH, ROI_HEIGHT*0.6));
	cv::threshold(digit, binaryImg, ROI_BINARY_THRESHOLD, 255, CV_THRESH_BINARY);
	resize(binaryImg, *des, Size(ROI_DIGIT_ONLY_WIDTH, ROI_DIGIT_ONLY_HEIGHT));
	binaryImg.release();
	digit.release();
}

void ImgProcessUtils::signImagePrepare(Mat* src, Mat* des)
{
	int signHeight = ROI_HEIGHT - (ROI_HEIGHT*0.5);
	Mat sign(*src, cv::Rect(0, ROI_HEIGHT*0.5, ROI_WIDTH*0.75, signHeight));
	Mat binaryImg;
	sign.copyTo(binaryImg);
	RecognitionUtils::halfBinary(&binaryImg, ROI_BINARY_THRESHOLD, 255);
	resize(binaryImg, *des, Size(ROI_SIGN_ONLY_WIDTH, ROI_SIGN_ONLY_HEIGHT));
	binaryImg.release();
	//sign.copyTo(*des);
	sign.release();
}

int ImgProcessUtils::checkBorder(int x, int y, int xBorder, int yBorder, int step)
{
	if (x >= xBorder || y >= yBorder || x < 0 || y < 0)
		return -1;
	else
		return x + y * step;
}

void ImgProcessUtils::checkColor(int idx, int x, int y, uchar* imgPtr, vector<TircPoint>* vec)
{
	if (idx != -1){
		if (imgPtr[idx] == 0){
			imgPtr[idx] = 255;
			TircPoint point;
			point.x = x;
			point.y = y;
			vec->push_back(point);
		}
	}
}

void ImgProcessUtils::remove3by3noise(Mat* img){
	uchar* ptr = (uchar*)img->data;
	int step1 = img->step * 1;
	int step2 = img->step * 2;
	int step3 = img->step * 3;
	int step4 = img->step * 4;
	for (int x = 0; x < img->cols - 5; x++){
		for (int y = 0; y < img->rows - 5; y++){
			int leftTopIdx = x + y*img->step;
			int squareBlackPoint =
				  ptr[leftTopIdx] +			ptr[leftTopIdx + 1] +		  ptr[leftTopIdx + 2] +		    ptr[leftTopIdx + 3] +		  ptr[leftTopIdx + 4]
				+ ptr[leftTopIdx + step1] + ptr[leftTopIdx + step1 + 4]
				+ ptr[leftTopIdx + step2] + ptr[leftTopIdx + step2 + 4]
				+ ptr[leftTopIdx + step3] + ptr[leftTopIdx + step3 + 4]
				+ ptr[leftTopIdx + step4] + ptr[leftTopIdx + step4 + 1] + ptr[leftTopIdx + step4 + 2] + ptr[leftTopIdx + step4 + 3] + ptr[leftTopIdx + step4 + 4];
			if (squareBlackPoint == 4080){
				//中間全填白
				ptr[leftTopIdx + step1 + 1] = 255;
				ptr[leftTopIdx + step1 + 2] = 255;
				ptr[leftTopIdx + step1 + 3] = 255;
				ptr[leftTopIdx + step2 + 1] = 255;
				ptr[leftTopIdx + step2 + 2] = 255;
				ptr[leftTopIdx + step2 + 3] = 255;
				ptr[leftTopIdx + step3 + 1] = 255;
				ptr[leftTopIdx + step3 + 2] = 255;
				ptr[leftTopIdx + step3 + 3] = 255;
			}
		}
	}
}

void ImgProcessUtils::removeLeftSideNoise(Mat* img)
{
	uchar* ptr = (uchar*)img->data;
	for (int y = 0; y < img->rows; y++){
		for (int x = 0; x < img->cols; x++){
			if (ptr[x + y*img->step] != 0)
				break;
			ptr[x + y*img->step] = 255;
		}
	}
}

void ImgProcessUtils::removeTopSideNoise(Mat* img)
{
	uchar* ptr = (uchar*)img->data;
	for (int x = 0; x < 10; x++){
		for (int y = 0; y < img->rows; y++){
			if (ptr[x + y*img->step] != 0)
				break;
			ptr[x + y*img->step] = 255;
		}
	}
}

void ImgProcessUtils::removeRightSideNoise(Mat* img){

	uchar* ptr = (uchar*)img->data;

	//先寫一個版本，這一段之後可能需要再精進
	for (int y = img->rows - 1; y >= 30; y--){
		for (int x = img->cols - 1; x >= 0; x--){
			if (ptr[x + y*img->step] != 0)
				break;
			ptr[x + y*img->step] = 255;
			//進入擴張填白
			vector<TircPoint> pointVector;
			TircPoint point;
			point.x = x;
			point.y = y;
			pointVector.push_back(point);
			for (vector<TircPoint>::iterator p = pointVector.begin(); p != pointVector.end();) {
				TircPoint tempP = *p;
				int idxLeft = checkBorder(		tempP.x - 1, tempP.y, img->cols, img->rows, img->step);
				int idxLeftTop = checkBorder(	tempP.x - 1, tempP.y - 1, img->cols, img->rows, img->step);
				int idxLeftBottom = checkBorder(tempP.x - 1, tempP.y + 1, img->cols, img->rows, img->step);
				int idxTop = checkBorder(		tempP.x,	 tempP.y - 1, img->cols, img->rows, img->step);
				int idxBottom = checkBorder(	tempP.x,	 tempP.y + 1, img->cols, img->rows, img->step);
				checkColor(idxLeft,			tempP.x - 1, tempP.y, ptr, &pointVector);
				checkColor(idxLeftTop,		tempP.x - 1, tempP.y - 1, ptr, &pointVector);
				checkColor(idxLeftBottom,	tempP.x - 1, tempP.y + 1, ptr, &pointVector);
				checkColor(idxTop,			tempP.x,	 tempP.y - 1, ptr, &pointVector);
				checkColor(idxBottom,		tempP.x,	 tempP.y + 1, ptr, &pointVector);

				p = pointVector.begin();
				p = pointVector.erase(p);
			}
		}
	}
}

bool ImgProcessUtils::preparePureDigitNsignImg(Mat* src, Mat* digit, Mat* sign)
{
	Mat binaryImg;
	cv::threshold(*src, binaryImg, ROI_BINARY_THRESHOLD, 255, CV_THRESH_BINARY);

	uchar* binaryImgPtr = (uchar*)binaryImg.data;
	//imshow("test", binaryImg);
	//cvWaitKey(5);

	//連著左側的點都填白
	removeLeftSideNoise(&binaryImg);

	//從上面跑出來的點也填白
	removeTopSideNoise(&binaryImg);

	//右側進入填白
	removeRightSideNoise(&binaryImg);

	//去除3*3以下pixel雜點
	remove3by3noise(&binaryImg);

	int firstLeftDectedPoint = -1;
	int topLeftDetectPoint = -1;
	int firstLeftDectedPointY = -1;
	//計算每個cols的累計 black point，找出最左邊的點
	int lastX = -1;
	for (int x = 0; x < binaryImg.cols; x++){
		int counter = 0;
		for (int y = 3; y < binaryImg.rows; y++){
			if (binaryImgPtr[x + y*binaryImg.step] == 0){
				counter++;
				if (firstLeftDectedPointY == -1)
					firstLeftDectedPointY = y;
			}
		}
		//cout << "x:" << x << " black:" << counter << endl;
		if (lastX == 0 && counter > 0){
			firstLeftDectedPoint = x;
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s 橫向掃的左界:%d 位置在：%d", CLASS_NAME, firstLeftDectedPoint, firstLeftDectedPointY);
#endif
			break;
		}
		lastX = counter;
	}

	//若是是下半部的先找到，則開始找上半部的
	int topYLimit = firstLeftDectedPointY - 35;
	if (firstLeftDectedPointY > 80){
		for (int x = 0; x < binaryImg.cols; x++){
			int counter = 0;
			for (int y = 3; y < topYLimit; y++){
				if (binaryImgPtr[x + y*binaryImg.step] == 0)
					counter++;
			}
			//cout << "x:" << x << " black:" << counter << endl;
			if (lastX == 0 && counter > 0){
				topLeftDetectPoint = x;
#ifndef MODE_DEMO
				TIRC_LOGGER_TRACE("%s 橫向掃的左界上:%d", CLASS_NAME, topLeftDetectPoint);
#endif
				break;
			}
			lastX = counter;
		}
	}

	//imshow("test1", binaryImg);
	//cvWaitKey(5);
	//代表可能是全黑的圖
	if (firstLeftDectedPoint == -1)
		return false;

	if (topLeftDetectPoint == -1)
		topLeftDetectPoint = firstLeftDectedPoint;

	//決定好最左邊的點之後，開始從上到下橫向掃50個點決定出關鍵的四個點
	int digit_top = -1, digit_bottom = -1, sign_top = -1, sign_bottom = -1;
	int lastY = -1;
	for (int y = 0; y < binaryImg.rows; y++){
		int counter = 0;
		for (int x = topLeftDetectPoint; x <= topLeftDetectPoint + 40; x++){
			if (binaryImgPtr[x + y*binaryImg.step] == 0)
				counter++;
		}

		if (lastY == 0 && counter > 0 && digit_top == -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s digit_top:%d", CLASS_NAME, y);
#endif
			digit_top = y;
		}
		if (lastY > 0 && counter == 0 && digit_bottom == -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s digit_bottom:%d", CLASS_NAME, y);
#endif
			digit_bottom = y - 1;
			//避雜訊
			if (digit_bottom - digit_top < 5){
				digit_top = -1;
				digit_bottom = -1;
			}
			else{
				break;
			}
		}
		lastY = counter;
	}
	lastY = -1;
	for (int y = digit_bottom + 2; y < binaryImg.rows; y++){
		int counter = 0;
		for (int x = firstLeftDectedPoint; x <= firstLeftDectedPoint + 30; x++){
			if (binaryImgPtr[x + y*binaryImg.step] == 0)
				counter++;
		}

		if (lastY == 0 && counter > 0 && digit_top != -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s sign_top:%d", CLASS_NAME, y);
#endif
			sign_top = y;
		}
		if (lastY > 0 && counter == 0 && digit_bottom != -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s sign_bottom:%d", CLASS_NAME, y);
#endif
			sign_bottom = y - 1;
			if (sign_bottom - sign_top < 5){
				sign_top = -1;
				sign_bottom = -1;
			}
			else{
				break;
			}
		}
		lastY = counter;
	}

	if (sign_bottom == -1)
		sign_bottom = binaryImg.rows - 1;

	//理論上這邊要做一下上界檢查，以便錯誤時中止程序，目前測試中，為了方便找錯誤，所以暫不處理
	if (digit_top == -1 || digit_bottom == -1 || sign_top == -1)
		return false;

	//決定好數字和符號的上下界後，開始分別找出數字和符號的左右界
	int digit_left = -1, digit_right = -1, sign_left = -1, sign_right = -1;
	lastX = -1;
	for (int x = firstLeftDectedPoint - 1; x < binaryImg.cols; x++){
		int counter = 0;
		for (int y = digit_top; y <= digit_bottom; y++){
			if (binaryImgPtr[x + y*binaryImg.step] == 0)
				counter++;
		}

		if (lastX == 0 && counter > 0 && digit_left == -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s digit_left:%d", CLASS_NAME, x);
#endif
			digit_left = x;
			//處理10的問題
			x += 25;
		}
		if (lastX > 0 && counter == 0 && digit_right == -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s digit_left:%d", CLASS_NAME, x);
#endif
			digit_right = x - 1;
			break;
		}

		lastX = counter;
	}

	lastX = -1;
	for (int x = firstLeftDectedPoint - 1; x < binaryImg.cols; x++){
		int counter = 0;
		for (int y = sign_top; y <= sign_bottom; y++){
			if (binaryImgPtr[x + y*binaryImg.step] == 0)
				counter++;
		}
		if (lastX == 0 && counter > 0 && sign_left == -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s sign_left:%d", CLASS_NAME, x);
#endif
			sign_left = x;
		}
		if (lastX > 0 && counter == 0 && sign_right == -1){
#ifndef MODE_DEMO
			TIRC_LOGGER_TRACE("%s sign_right:%d", CLASS_NAME, x);
#endif
			sign_right = x - 1;
			break;
		}
		lastX = counter;
	}

	//理論上這邊要做一下上界檢查，以便錯誤時中止程序，目前測試中，為了方便找錯誤，所以暫不處理
	if (digit_left == -1 || digit_right == -1 || sign_left == -1 || sign_right == -1)
		return false;

	*digit = binaryImg(cv::Rect(digit_left, digit_top, digit_right - digit_left, digit_bottom - digit_top));
	*sign = (*src)(cv::Rect(sign_left, sign_top, sign_right - sign_left, sign_bottom - sign_top));

	binaryImg.release();

	return true;
}

bool ImgProcessUtils::imagePostProcess1(Mat* src, Mat* digit, Mat* sign)
{
	digitImagePrepare(src, digit);
	signImagePrepare(src, sign);
	return true;
}

bool ImgProcessUtils::imagePostProcess2(Mat* src, Mat* digit, Mat* sign)
{
	Mat digitImg, signImg;
	if (!preparePureDigitNsignImg(src, &digitImg, &signImg)){
		TIRC_LOGGER_ERROR("%s preparePureDigitNsignImg failed!", CLASS_NAME);
		return false;
	}
	//digit內部已處理2值化，因此後面處理sign就好
	RecognitionUtils::halfBinary(&signImg, ROI_BINARY_THRESHOLD, 255);
	resize(digitImg, *digit, Size(ROI_PURE_DIGIT_ONLY_WIDTH, ROI_PURE_DIGIT_ONLY_HEIGHT));
	resize(signImg, *sign, Size(ROI_PURE_SIGN_ONLY_WIDTH, ROI_PURE_SIGN_ONLY_HEIGHT));
	return true;
}
