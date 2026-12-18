import XCTest

final class PersistenceSmokeUITests: XCTestCase {

    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    @MainActor
    func testTimerSaveAndDataStoreSettingPersistAcrossRelaunch() throws {
        let app = XCUIApplication()
        app.launch()

        let isPad = UIDevice.current.userInterfaceIdiom == .pad

        // 1. Verify top app bar title renders cleanly.
        let appTitle = app.staticTexts["Simple Speech Timer"]
        XCTAssertTrue(appTitle.waitForExistence(timeout: 15), "Expected Simple Speech Timer title in top bar")

        // 2. Open Settings, verify no Android-only copy, and toggle Keep screen on (DataStore).
        let settingsButton = app.buttons["Settings"]
        XCTAssertTrue(settingsButton.waitForExistence(timeout: 10), "Expected Settings button")
        settingsButton.tap()

        let settingsTitle = app.staticTexts["Settings"]
        XCTAssertTrue(settingsTitle.waitForExistence(timeout: 10), "Expected Settings screen")
        XCTAssertFalse(
            app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS[c] 'Dynamic color'")).firstMatch.exists,
            "Android-only Dynamic color setting must not appear on iOS"
        )
        XCTAssertFalse(
            app.descendants(matching: .any).matching(NSPredicate(format: "label CONTAINS[c] 'Google Play'")).firstMatch.exists,
            "Android-only Google Play copy must not appear on iOS"
        )

        let firstSwitch = app.switches.firstMatch
        for _ in 0..<3 {
            if firstSwitch.exists && firstSwitch.isHittable {
                break
            }
            app.swipeUp()
        }
        XCTAssertTrue(firstSwitch.waitForExistence(timeout: 5), "Expected a setting switch in Settings")
        let initialSwitchValue = (firstSwitch.value as? String) ?? ""
        firstSwitch.tap()

        let toggledExpectation = XCTNSPredicateExpectation(
            predicate: NSPredicate(format: "value != %@", initialSwitchValue),
            object: firstSwitch
        )
        wait(for: [toggledExpectation], timeout: 5)
        let toggledValue = (firstSwitch.value as? String) ?? ""
        XCTAssertNotEqual(initialSwitchValue, toggledValue, "DataStore switch should change state")

        let backButton = app.buttons["Back"]
        XCTAssertTrue(backButton.waitForExistence(timeout: 5), "Expected Back button in Settings")
        backButton.tap()
        XCTAssertTrue(appTitle.waitForExistence(timeout: 10), "Expected return to main screen")

        // 3. Open Table Topics preset, run timer briefly, pause, and save a speaker to Room.
        let tableTopicsPredicate = NSPredicate(format: "label CONTAINS[c] 'Table Topics'")
        let tableTopicsCard = app.buttons.matching(tableTopicsPredicate).firstMatch
        XCTAssertTrue(tableTopicsCard.waitForExistence(timeout: 10), "Expected Table Topics preset card")
        tableTopicsCard.tap()

        let startButton = app.buttons["Start timer"]
        XCTAssertTrue(startButton.waitForExistence(timeout: 10), "Expected Start timer button")
        startButton.tap()

        // Let the timer tick past 00:00 so Save becomes available when paused.
        let pauseButton = app.buttons["Pause timer"]
        XCTAssertTrue(pauseButton.waitForExistence(timeout: 5), "Expected Pause timer button while running")
        Thread.sleep(forTimeInterval: 1.5)
        pauseButton.tap()

        let saveResultButton = app.buttons["Save result"]
        XCTAssertTrue(saveResultButton.waitForExistence(timeout: 10), "Expected Save result button when paused")
        saveResultButton.tap()

        let speakerName = isPad ? "iPad Speaker" : "iPhone Speaker"
        let nameField = app.textViews["Speaker's Name"]
        XCTAssertTrue(nameField.waitForExistence(timeout: 10), "Expected Speaker's Name text view")
        nameField.tap()
        nameField.typeText(speakerName)

        let saveConfirmButton = app.buttons["Save"]
        XCTAssertTrue(saveConfirmButton.waitForExistence(timeout: 5), "Expected Save button in dialog")
        saveConfirmButton.tap()

        // Navigate back to Speeches (confirming leave dialog because time > 0).
        XCTAssertTrue(backButton.waitForExistence(timeout: 5), "Expected Back button on Timer screen")
        backButton.tap()
        let leaveButton = app.buttons["Leave"]
        if leaveButton.waitForExistence(timeout: 5) {
            leaveButton.tap()
        }
        XCTAssertTrue(appTitle.waitForExistence(timeout: 10), "Expected return to main screen after leaving timer")

        // 4. Open Saved Data tab and verify saved speaker appears (and adaptive grid on iPad).
        let savedTab = app.descendants(matching: .any).matching(NSPredicate(format: "label == 'Saved Data'")).firstMatch
        XCTAssertTrue(savedTab.waitForExistence(timeout: 5), "Expected Saved Data navigation item")
        savedTab.tap()

        let speakerPredicate = NSPredicate(format: "label CONTAINS[c] %@", speakerName)
        let savedSpeaker = app.descendants(matching: .any).matching(speakerPredicate).firstMatch
        XCTAssertTrue(savedSpeaker.waitForExistence(timeout: 10), "Saved speaker should appear in Saved Data")
        if isPad {
            let grid = app.descendants(matching: .any).matching(identifier: "saved_data_grid").firstMatch
            XCTAssertTrue(grid.waitForExistence(timeout: 5), "Expected adaptive saved_data_grid on iPad")
        }

        // 5. Terminate and cold-relaunch the app.
        app.terminate()
        app.launch()

        // 6. Verify saved speaker survived cold relaunch (Room persistence on disk).
        XCTAssertTrue(appTitle.waitForExistence(timeout: 15), "Expected app title after relaunch")
        let recentSpeaker = app.descendants(matching: .any).matching(speakerPredicate).firstMatch
        XCTAssertTrue(recentSpeaker.waitForExistence(timeout: 10), "Saved speaker must persist across cold relaunch")

        // 7. Verify DataStore preference survived cold relaunch.
        XCTAssertTrue(settingsButton.waitForExistence(timeout: 5))
        settingsButton.tap()
        let reloadedSwitch = app.switches.firstMatch
        for _ in 0..<3 {
            if reloadedSwitch.exists {
                break
            }
            app.swipeUp()
        }
        XCTAssertTrue(reloadedSwitch.waitForExistence(timeout: 5))
        XCTAssertEqual(
            (reloadedSwitch.value as? String) ?? "",
            toggledValue,
            "DataStore preference must persist across cold relaunch"
        )
    }
}
