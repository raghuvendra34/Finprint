#!/bin/sh
exec java -XX:+TieredCompilation -XX:TieredStopAtLevel=1 -jar finprint-api-0.1.0.jar
