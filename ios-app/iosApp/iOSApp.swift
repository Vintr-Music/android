import SwiftUI
import feature_app

@main
struct iOSApp: App {
    init() {
        AppInitializer.shared.initialize(appVersionName: "0.6.2 Preview", extraModules: [])
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}
