.PHONY: setup start setup-windows build build-windows test test-windows lint lint-windows

setup:
	./gradlew build

start:
	./gradlew bootRun

setup-windows:
	.\gradlew.bat build

build:
	./gradlew build

build-windows:
	.\gradlew.bat build

test:
	./gradlew test

test-windows:
	.\gradlew.bat test

lint:
	./gradlew spotlessCheck

lint-windows:
	.\gradlew.bat spotlessCheck