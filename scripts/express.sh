#!/bin/bash

docker run -d --name mongo-express -e ME_CONFIG_MONGODB_SERVER=192.168.1.15 -p 8081:8081 mongo-express:latest
