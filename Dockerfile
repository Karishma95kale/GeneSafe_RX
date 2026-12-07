FROM tomcat:9.0-jdk21-temurin

WORKDIR /app

COPY src/ /tmp/build/src/
COPY lib/ /tmp/build/lib/
COPY webcontent/ /tmp/stage/
COPY WEB-INF/web.xml /tmp/stage/WEB-INF/web.xml
COPY data/ /app/data/

RUN mkdir -p /tmp/stage/WEB-INF/classes /tmp/stage/WEB-INF/lib && \
    javac --release 21 -d /tmp/stage/WEB-INF/classes \
      -classpath "/tmp/build/lib/gson-2.10.1.jar:/tmp/build/lib/jbcrypt-0.4.jar:/tmp/build/lib/mysql-connector-j-8.3.0.jar:/tmp/build/lib/servlet-api.jar" \
      /tmp/build/src/*.java && \
    cp /tmp/build/lib/gson-2.10.1.jar /tmp/build/lib/jbcrypt-0.4.jar /tmp/build/lib/mysql-connector-j-8.3.0.jar /tmp/stage/WEB-INF/lib/ && \
    rm -rf /usr/local/tomcat/webapps/* && \
    cd /tmp/stage && jar -cf /usr/local/tomcat/webapps/ROOT.war . && \
    rm -rf /tmp/build /tmp/stage

EXPOSE 8080
CMD ["catalina.sh", "run"]
