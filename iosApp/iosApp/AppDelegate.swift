import UIKit
import Shared

class AppDelegate: NSObject, UIApplicationDelegate {
    lazy var applicationComponent = IosAppComponent.companion.create()
    lazy var uiComponent = IosActivityUiComponent.companion.create(
        applicationComponent: applicationComponent
    )
}
