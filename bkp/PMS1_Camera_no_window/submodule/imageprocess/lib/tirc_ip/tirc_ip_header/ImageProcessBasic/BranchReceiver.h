/**
* 檔案名稱: BranchReceiver.h
* 檔案摘要: 資料分支使用。
* 版本編號: 0.0.1
* 作者:	 Jim
* 完成日期: 2015.9.2
* 修改記錄：
*			版號: 0.0.1 修改日期: 2015.9.2
*			修改內容: 初版建立 修改人: Jim
*/
#ifndef BRANCH_RECEIVER_H_
#define BRANCH_RECEIVER_H_
#include "IReceiver.h"
#include "log_init.h"
#include "BlockQueue.h"
/**
* 檔案名稱: BranchReceiver.h
* 檔案摘要: 資料分流程式
* 版本編號: 0.0.2
* 作者:	 Jim
* 修改記錄：
*		版號: 0.0.1 修改日期: 2015/11/1 修改人: Jim
*			修改內容: 初版建立
*
*       版號: 0.0.2 修改日期: 2016/1/13 修改人: Jim
*			修改內容: 配合增加imgInput metadata。
*/
#include <opencv/cv.h>
#include <opencv2/core/core.hpp>
#include <opencv2/highgui/highgui.hpp>

#define QUEUE_DEFAULT_CAPACITY 1000

using namespace std;
using namespace cv;

class BranchReceiver : public IReceiver {
public:
	BranchReceiver();
	~BranchReceiver();
	virtual void onStart() override;
	virtual void onStop() override;
	virtual void imgInput(cv::Mat* img, std::string* metadata) override;
	virtual void addBranch(IReceiver* branch) override;
	virtual std::vector<IReceiver*>* getBranches() override;
private:
	vector<IReceiver*> branchList;
};
#endif // end of MY_ALGORITHM_H_