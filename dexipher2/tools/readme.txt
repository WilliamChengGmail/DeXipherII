檔案說明:
1. Enc2QRCode.bat  - 將資料編碼成QRCode
2. MS842BarReader.bat - MS842BarReader測試程式，將QRCode影像解碼組成ENC檔案

簡易使用:
1. Enc2QRCode.bat --enc_name BigTest20190805 BigTest_ENC_20190221_1_ZIPPED_COMBIN.enc
2. 執行 MS842BarReader.bat，並接上MS842BarReader，掃描QRCode，一旦完整序列掃描成功，將產生一個output.enc，按enter結束程式

參數說明:
Usage: Enc2QRCode [options] file
  Options:
    --help
      Prints this help message
    --width
      Image width
      Default: 600
    --height
      Image height
      Default: 600
    --image_format
      Image output format, such as PNG, JPG, GIF
      Default: PNG
    --enc_name
      enc name
      Default: test_enc
    --character
      characters per image (includes header info)
      Default: 1200
    --output
      output folder
      Default: .

詳細範例:
Enc2QRCode --character 1000 --enc_name my_enc_name --output "d:\temp" "d:\enc\test.enc"
1.每個QRCode包含1000個字元
2.enc識別名稱為my_enc_name
3.QRCode影像輸出目錄為d:\temp
4.輸入的enc檔案為d:\enc\test.enc


