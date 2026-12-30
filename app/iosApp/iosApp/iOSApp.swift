import RafApp
import SwiftUI

@main
struct iOSApp: App {
    init() {
        MainViewControllerKt.startRafOnIos()
    }

    var body: some Scene {
        WindowGroup {
            ComposeView().ignoresSafeArea()
        }
    }
}

/// The app that is written in Kotlin, in a window of iOS.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ controller: UIViewController, context: Context) {}
}
