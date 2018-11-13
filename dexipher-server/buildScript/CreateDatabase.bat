@ECHO OFF
cd %1
sqlcmd -S localhost\dexipher -U sa -P PlexBio -i %1/db_install.sql -v path="%1" -o %2
