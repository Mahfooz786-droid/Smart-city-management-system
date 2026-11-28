#!/bin/sh
# Honour the port the platform gives us (Render/Railway set $PORT); Tomcat's
# stock connector listens on 8080, so rewrite just that attribute once.
PORT="${PORT:-8080}"
sed -i "s/port=\"8080\"/port=\"${PORT}\"/" /usr/local/tomcat/conf/server.xml
echo "Smart City starting on port ${PORT}"
exec /usr/local/tomcat/bin/catalina.sh run
