import SwiftUI

@main
struct JuniorCollegeApp: App {
    @StateObject private var session = CollegeSessionStore()

    var body: some Scene {
        WindowGroup {
            if session.accessToken == nil {
                LoginView(session: session)
            } else {
                MainTabsView(session: session)
            }
        }
    }
}
