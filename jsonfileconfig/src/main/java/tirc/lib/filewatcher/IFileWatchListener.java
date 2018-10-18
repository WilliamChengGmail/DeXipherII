package tirc.lib.filewatcher;

import java.nio.file.WatchEvent.Kind;

public interface IFileWatchListener {
	public boolean onNotify(Kind<?> kind, String fileName);
}
