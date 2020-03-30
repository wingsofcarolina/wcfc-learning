#!/bin/bash

QUESTION=$1
ANSWER=$2

curl -d "[ {\"question\":\"${QUESTION}\", \"answer\":\"${ANSWER}\"} ]" -H "Content-Type: application/json" -X POST http://localhost:9320/api/add

