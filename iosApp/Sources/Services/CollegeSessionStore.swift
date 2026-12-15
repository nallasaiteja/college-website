import Foundation

struct AuthUserDTO: Codable {
    let id: String
    let username: String
    let fullName: String
    let role: String
    let campusCode: String
    let campusName: String
}

struct LoginResponseDTO: Codable {
    let accessToken: String
    let user: AuthUserDTO
}

struct StudentItemDTO: Codable, Identifiable {
    let id: String
    let admissionNumber: String
    let fullName: String
    let coachingTrack: String?
}

@MainActor
final class CollegeSessionStore: ObservableObject {
    @Published var serverUrl: String = "http://localhost:8080"
    @Published var accessToken: String?
    @Published var currentUser: AuthUserDTO?
    @Published var students: [StudentItemDTO] = []
    @Published var errorMessage: String?

    func signIn(username: String, password: String, campusCode: String) async {
        guard let url = URL(string: "\(serverUrl)/api/v1/auth/login") else { return }
        var req = URLRequest(url: url)
        req.httpMethod = "POST"
        req.setValue("application/json", forHTTPHeaderField: "Content-Type")
        let body = ["username": username, "password": password, "campusCode": campusCode]
        req.httpBody = try? JSONSerialization.data(withJSONObject: body)

        do {
            let (data, response) = try await URLSession.shared.data(for: req)
            guard let http = response as? HTTPURLResponse, (200...299).contains(http.statusCode) else {
                errorMessage = "Invalid credentials or server unreachable"
                return
            }
            let decoded = try JSONDecoder().decode(LoginResponseDTO.self, from: data)
            self.accessToken = decoded.accessToken
            self.currentUser = decoded.user
            await loadStudents()
        } catch {
            errorMessage = error.localizedDescription
        }
    }

    func loadStudents() async {
        guard let token = accessToken, let url = URL(string: "\(serverUrl)/api/v1/students") else { return }
        var req = URLRequest(url: url)
        req.setValue("Bearer \(token)", forHTTPHeaderField: "Authorization")
        if let (data, _) = try? await URLSession.shared.data(for: req),
           let list = try? JSONDecoder().decode([StudentItemDTO].self, from: data) {
            self.students = list
        }
    }

    func signOut() {
        accessToken = nil
        currentUser = nil
        students = []
    }
}
