.PHONY: setup start setup-windows lint lint-windows

setup:
	./gradlew build

start:
	./gradlew bootRun

setup-windows:
	.\gradlew.bat build

lint:
	./gradlew spotlessCheck

lint-windows:
	.\gradlew.bat spotlessCheck