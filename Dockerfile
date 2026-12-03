FROM tomcat:10.1-jre17-temurin

COPY build/libs/ROOT.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080
CMD ["catalina.sh", "run"]
