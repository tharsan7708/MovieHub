
FROM tomcat:9.0-jdk17-temurin

# Deploy MovieHub as the root web application
COPY MovieHub.war /usr/local/tomcat/webapps/ROOT.war

EXPOSE 8080

CMD ["catalina.sh", "run"]
