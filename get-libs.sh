#!/bin/sh
cd "$(dirname "$0")"
mvn dependency:copy-dependencies -DoutputDirectory=lib
