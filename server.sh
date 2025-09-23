#!/usr/bin/env sh

CP=rest-api/target/lib/*:rest-api/target/rest-api-1.0-SNAPSHOT.jar
APP=com.example.RestApiApplication

java -cp $CP $APP db drop-all --confirm-delete-everything rest-api/config.yml
java -cp $CP $APP db migrate rest-api/config.yml
java -cp $CP $APP server rest-api/config.yml