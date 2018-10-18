# README #

Json file config

### 安裝方法 ###

```
<dependency>
	<groupId>tirc.lib</groupId>
	<artifactId>json_file_config</artifactId>
	<version>0.0.1</version>
</dependency>
```

目前版本與OOError專案相依

```
<dependency>
	<groupId>tirc.lib</groupId>
	<artifactId>OOError</artifactId>
	<version>0.0.1</version>
</dependency>
```

### 讀寫Json檔案 ###

使用JsonFileManager物件進行Json檔案讀取

```
/** 讀取檔案
 * @param fileName 檔案名稱
 * @param valueType Json檔案類別
 * @return 回傳Json物件，或者是讀取錯誤
 */
<T> Result<T> read(String fileName, Class<T> valueType)

/** 儲存檔案
 * @param fileName 檔案名稱
 * @param object Json物件
 * @return 若有錯誤則回傳
 */
BaseErr save(String fileName, Object object)

/** 儲存檔案，自動產生資料檔
 * @param path 檔案路徑，若不存在則自動產生
 * @param fileName 檔案名稱
 * @param object Json物件
 * @return 若有錯誤則回傳
 */
public static BaseErr save(String path, String fileName, Object object)

/** 讀取檔案，若發現不存在則讀取default檔案
 * @param fileName 目標讀取檔案
 * @param defaultName default檔案
 * @param valueType 讀取的類別
 * @return 回傳Json物件，或者是讀取錯誤
 */
<T> Result<T> readORCopyDefault(String fileName, String defaultName, Class<T> valueType)

/** 讀取resource中的檔案，目前使用來讀取jar檔中的內容
 * @param fileName 目標讀取檔案
 * @param valueType 讀取的類別
 * @return 回傳Json物件，或者是讀取錯誤
 */
<T> Result<T> readFromResource(String fileName, Class<T> valueType)
```

### 使用Json檔案輔助格式 ###

在繼承BasicJsonConfig類別後，即可使用 copy, reload, toString 等基本功能。

```
class UserSettings extends BasicJsonConfig
```

### 檔案監控 ###

在檔案發生修改時觸發原檔案更新，輸入的BasicJsonConfig物件需複寫下列方法，才能自動提供檔案監控機制。
* getWatchFileName方法：以提供欲監控檔案名稱。
* getWatchFileFullPath方法：以提供完整路徑，用來reload檔案。

```
FileWatcher fw = new FileWatcher(); 
fw.setWatchFolder(".");
fw.addWatchFile( basicJsonConfig );
fw.init();
```

客製化檔案修改發生時事件範例

```

FileWatcher fw = new FileWatcher();
fw.setWatchFolder(".");
fw.addWatchFile( file_name , new IFileWatchListener() {
	public void onNotify(Kind<?> kind, String fileName) {
		if(kind == StandardWatchEventKinds.ENTRY_MODIFY) {
			// put your code here
		}
	}
});
fw.init();
```

程式結束時記得呼叫

```
fw.deinit();
```


## Release Note ##

### v0.0.2 ###
* 增加加密檔案讀取與儲存功能

### v0.0.1 Release date: 2018/4/24 ###
* 支援將物件以json格存儲存與讀取
* 支援若使用者參數檔不存在，則程式開啟時自動複製Default參數檔功能
* 支援修改檔案時即時更新記憶體中物件
* 支援讀取jar檔中唯讀型態之檔案格式
* 可自動列印與複製物件內所有變數