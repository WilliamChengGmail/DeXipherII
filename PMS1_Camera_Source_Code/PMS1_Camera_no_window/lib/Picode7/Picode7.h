#define DLLDIR   __declspec(dllexport)     // export DLL information

#include "BetterId.h"

#ifndef PICODE7_H_
#define PICODE7_H_

namespace Picode7 {

#ifdef    __cplusplus
	extern "C" {
#endif    /*    __cplusplus    */
	eRetCode_t DLLDIR eFastId_V7(xImgProcessInfo_t *xImgInfo);

#ifdef    __cplusplus
	}
}
#endif    /*    __cplusplus    */

#endif //PICODE7_H_
