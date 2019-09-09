sqlcmd  -S localhost\dexipher -U sa -P PlexBio -s " " -W -v P1=%1 -i list_schema.sql
