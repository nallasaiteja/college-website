import SwiftUI

struct LoginView: View {
    @ObservedObject var session: CollegeSessionStore
    @State private var username = "principal"
    @State private var password = ""
    @State private var campusCode = "JCE-HYD"

    var body: some View {
        NavigationStack {
            Form {
                Section("Deployment Server (AWS or On-Premises)") {
                    TextField("API Base URL", text: $session.serverUrl)
                        .textInputAutocapitalization(.never)
                        .keyboardType(.URL)
                    Picker("Campus", selection: $campusCode) {
                        Text("JCE-HYD (AWS Cloud)").tag("JCE-HYD")
                        Text("JCE-VIJ (On-Premises)").tag("JCE-VIJ")
                    }
                }
                Section("Campus Credentials") {
                    TextField("Username", text: $username)
                        .textInputAutocapitalization(.never)
                    SecureField("Password", text: $password)
                }
                if let err = session.errorMessage {
                    Text(err).foregroundStyle(.red).font(.caption)
                }
                Button("Sign In to Merugu Junior College") {
                    Task { await session.signIn(username: username, password: password, campusCode: campusCode) }
                }
            }
            .navigationTitle("Junior College ERP")
        }
    }
}

struct MainTabsView: View {
    @ObservedObject var session: CollegeSessionStore

    var body: some View {
        TabView {
            NavigationStack {
                List(session.students) { student in
                    VStack(alignment: .leading) {
                        Text(student.fullName).font(.headline)
                        Text("\(student.admissionNumber) • \(student.coachingTrack ?? "REGULAR")")
                            .font(.caption)
                            .foregroundStyle(.secondary)
                    }
                }
                .navigationTitle(session.currentUser?.campusCode ?? "Campus")
                .toolbar {
                    Button("Sign Out") { session.signOut() }
                }
            }
            .tabItem { Label("Students", systemImage: "graduationcap") }

            Text("Attendance, Fees, Mark Lists & AI Assistant connected via JuniorCollegeShared XCFramework")
                .padding()
                .tabItem { Label("ERP Modules", systemImage: "square.grid.2x2") }
        }
    }
}
