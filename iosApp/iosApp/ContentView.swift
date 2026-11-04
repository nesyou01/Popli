import UIKit
import SwiftUI
import Shared

struct ComposeView: UIViewControllerRepresentable {
    let component: IosActivityUiComponent

    func makeUIViewController(context: Self.Context) -> UIViewController {
        component.iosContent.controller()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Self.Context) {}
}

struct ContentView: View {
    let component: IosActivityUiComponent

    var body: some View {
        ComposeView(component: component)
            .ignoresSafeArea()
    }
}
