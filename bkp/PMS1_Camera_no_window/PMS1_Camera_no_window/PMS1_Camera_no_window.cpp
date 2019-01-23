// PMS1_Camera_no_window.cpp : 定義應用程式的進入點。
//

//#include "stdafx.h"
#include "PMS1_Camera_no_window.h"
#include <stdio.h>
#include <io.h>
#include <fcntl.h>
#include <string>
#include <iostream>

#include "PMS1_MainExecutor.h"

#define MAX_LOADSTRING 100

// 全域變數: 
HINSTANCE hInst;								// 目前執行個體
TCHAR szTitle[MAX_LOADSTRING];					// 標題列文字
TCHAR szWindowClass[MAX_LOADSTRING];			// 主視窗類別名稱

// 這個程式碼模組中所包含之函式的向前宣告: 
ATOM				MyRegisterClass(HINSTANCE hInstance);
BOOL				InitInstance(HINSTANCE, int);
LRESULT CALLBACK	WndProc(HWND, UINT, WPARAM, LPARAM);
INT_PTR CALLBACK	About(HWND, UINT, WPARAM, LPARAM);

int APIENTRY _tWinMain(_In_ HINSTANCE hInstance,
                     _In_opt_ HINSTANCE hPrevInstance,
                     _In_ LPTSTR    lpCmdLine,
                     _In_ int       nCmdShow)
{
	bool b_with_console = true; //是否加入console
	//parse commandline
	LPWSTR *szArgList;
	int argCount;
	szArgList = CommandLineToArgvW(GetCommandLineW(), &argCount);
	if (szArgList == NULL) {
		printf("Unable to parse command line\n");
		return 10;
	}

	for (int i = 0; i < argCount; i++) {

		printf("%d: %ws\n", i, szArgList[i]);
		if (wcscmp(L"/S", szArgList[i]) == 0 || wcscmp(L"/s", szArgList[i]) == 0)
			b_with_console = false;
	}
	LocalFree(szArgList);
	
	UNREFERENCED_PARAMETER(hPrevInstance);
	UNREFERENCED_PARAMETER(lpCmdLine);

 	// TODO:  在此置入程式碼。
	string java_pub_port, java_pull_port, java_stream_port;
	string camera_setting_folder;
	bool b_vertical_flip;
	bool b_horizontal_flip;
	
	string property_file_name = "camera.properties";
	PMS1_PropertyReader::read_camera_port(property_file_name,
		java_pub_port,
		java_pull_port,
		java_stream_port,
		camera_setting_folder,
		b_vertical_flip,
		b_horizontal_flip);
	
	// Jim: 加入console
	if (b_with_console){
		AllocConsole();

		HANDLE handle_out = GetStdHandle(STD_OUTPUT_HANDLE);
		int hCrt = _open_osfhandle((long)handle_out, _O_TEXT);
		FILE* hf_out = _fdopen(hCrt, "w");
		setvbuf(hf_out, NULL, _IONBF, 1);
		*stdout = *hf_out;

		HANDLE handle_in = GetStdHandle(STD_INPUT_HANDLE);
		hCrt = _open_osfhandle((long)handle_in, _O_TEXT);
		FILE* hf_in = _fdopen(hCrt, "r");
		setvbuf(hf_in, NULL, _IONBF, 128);
		*stdin = *hf_in;
	}
	// End of 加入Console

	MSG msg;
	HACCEL hAccelTable;

	// 初始化全域字串
	LoadString(hInstance, IDS_APP_TITLE, szTitle, MAX_LOADSTRING);
	LoadString(hInstance, IDC_PMS1_CAMERA_NO_WINDOW, szWindowClass, MAX_LOADSTRING);
	MyRegisterClass(hInstance);

	// 執行應用程式初始設定: 
	if (!InitInstance (hInstance, nCmdShow))
	{
		return FALSE;
	}

	hAccelTable = LoadAccelerators(hInstance, MAKEINTRESOURCE(IDC_PMS1_CAMERA_NO_WINDOW));

	// 主訊息迴圈: 
	//while (GetMessage(&msg, NULL, 0, 0))
	//{
	//	if (!TranslateAccelerator(msg.hwnd, hAccelTable, &msg))
	//	{
	//		TranslateMessage(&msg);
	//		DispatchMessage(&msg);
	//	}
	//}
	//
	//return (int) msg.wParam;

	// Jim: 主訊息迴圈
	LOG_INIT();

	

	// Program lock
	HANDLE hMutex = CreateMutex(NULL, false, "PMS1_camera_lock");
	if (GetLastError() == ERROR_ALREADY_EXISTS)
	{
		CloseHandle(hMutex);
		LOG_ERROR("Main", "PMS1 Camera is already running!");
		if (b_with_console)
			system("pause");
		return 0;
	}

	//for log
	PMS1_PropertyReader::read_camera_port(property_file_name,
		java_pub_port,
		java_pull_port,
		java_stream_port,
		camera_setting_folder,
		b_vertical_flip,
		b_horizontal_flip);

	PMS1_MainExecutor* mainExecutor = new PMS1_MainExecutor();
	mainExecutor->camera_setting_folder = camera_setting_folder;
	mainExecutor->b_vertical_flip = b_vertical_flip;
	mainExecutor->b_horizontal_flip = b_horizontal_flip;

	mainExecutor->initZMQ(java_pub_port, java_pull_port, java_stream_port);

	mainExecutor->doMainThread(b_with_console);

	if (!b_with_console){
		while (true) {
			Sleep(100);
		}
	}

	delete mainExecutor;
	// release program lock
	CloseHandle(hMutex);
	return 0;
}



//
//  函式:  MyRegisterClass()
//
//  用途:  註冊視窗類別。
//
ATOM MyRegisterClass(HINSTANCE hInstance)
{
	WNDCLASSEX wcex;

	wcex.cbSize = sizeof(WNDCLASSEX);

	wcex.style			= CS_HREDRAW | CS_VREDRAW;
	wcex.lpfnWndProc	= WndProc;
	wcex.cbClsExtra		= 0;
	wcex.cbWndExtra		= 0;
	wcex.hInstance		= hInstance;
	wcex.hIcon			= LoadIcon(hInstance, MAKEINTRESOURCE(IDI_PMS1_CAMERA_NO_WINDOW));
	wcex.hCursor		= LoadCursor(NULL, IDC_ARROW);
	wcex.hbrBackground	= (HBRUSH)(COLOR_WINDOW+1);
	wcex.lpszMenuName	= MAKEINTRESOURCE(IDC_PMS1_CAMERA_NO_WINDOW);
	wcex.lpszClassName	= szWindowClass;
	wcex.hIconSm		= LoadIcon(wcex.hInstance, MAKEINTRESOURCE(IDI_SMALL));

	return RegisterClassEx(&wcex);
}

//
//   函式:  InitInstance(HINSTANCE, int)
//
//   用途:  儲存執行個體控制代碼並且建立主視窗
//
//   註解: 
//
//        在這個函式中，我們會將執行個體控制代碼儲存在全域變數中，
//        並且建立和顯示主程式視窗。
//
BOOL InitInstance(HINSTANCE hInstance, int nCmdShow)
{
   HWND hWnd;

   hInst = hInstance; // 將執行個體控制代碼儲存在全域變數中

   hWnd = CreateWindow(szWindowClass, szTitle, WS_OVERLAPPEDWINDOW,
      CW_USEDEFAULT, 0, CW_USEDEFAULT, 0, NULL, NULL, hInstance, NULL);

   if (!hWnd)
   {
      return FALSE;
   }

   //ShowWindow(hWnd, nCmdShow);
   UpdateWindow(hWnd);

   return TRUE;
}

//
//  函式:  WndProc(HWND, UINT, WPARAM, LPARAM)
//
//  用途:     處理主視窗的訊息。
//
//  WM_COMMAND	- 處理應用程式功能表
//  WM_PAINT	- 繪製主視窗
//  WM_DESTROY	- 顯示結束訊息然後返回
//
//
LRESULT CALLBACK WndProc(HWND hWnd, UINT message, WPARAM wParam, LPARAM lParam)
{
	int wmId, wmEvent;
	PAINTSTRUCT ps;
	HDC hdc;

	switch (message)
	{
	case WM_COMMAND:
		wmId    = LOWORD(wParam);
		wmEvent = HIWORD(wParam);
		// 剖析功能表選取項目: 
		switch (wmId)
		{
		case IDM_ABOUT:
			DialogBox(hInst, MAKEINTRESOURCE(IDD_ABOUTBOX), hWnd, About);
			break;
		case IDM_EXIT:
			DestroyWindow(hWnd);
			break;
		default:
			return DefWindowProc(hWnd, message, wParam, lParam);
		}
		break;
	case WM_PAINT:
		hdc = BeginPaint(hWnd, &ps);
		// TODO:  在此加入任何繪圖程式碼...
		EndPaint(hWnd, &ps);
		break;
	case WM_DESTROY:
		PostQuitMessage(0);
		break;
	default:
		return DefWindowProc(hWnd, message, wParam, lParam);
	}
	return 0;
}

// [關於] 方塊的訊息處理常式。
INT_PTR CALLBACK About(HWND hDlg, UINT message, WPARAM wParam, LPARAM lParam)
{
	UNREFERENCED_PARAMETER(lParam);
	switch (message)
	{
	case WM_INITDIALOG:
		return (INT_PTR)TRUE;

	case WM_COMMAND:
		if (LOWORD(wParam) == IDOK || LOWORD(wParam) == IDCANCEL)
		{
			EndDialog(hDlg, LOWORD(wParam));
			return (INT_PTR)TRUE;
		}
		break;
	}
	return (INT_PTR)FALSE;
}
