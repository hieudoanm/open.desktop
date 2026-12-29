ANDROID_DIR := packages/apps/native/mobile/android

.PHONY: all format lint test build verify assets icons

all: lint test build

format:
	cd $(ANDROID_DIR) && ./gradlew spotlessApply

lint:
	cd $(ANDROID_DIR) && ./gradlew spotlessCheck :app:lintDebug

test:
	cd $(ANDROID_DIR) && ./gradlew test

build:
	cd $(ANDROID_DIR) && ./gradlew :app:assembleDebug

verify: lint test build

assets: icons

icons:
	./assets/svg-to-png.sh
