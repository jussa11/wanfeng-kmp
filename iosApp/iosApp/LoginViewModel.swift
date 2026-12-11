import Foundation
import Shared

/// 登录页视图模型：桥接 SwiftUI 与 KMP 共享层的 ApiClient
@MainActor
final class LoginViewModel: ObservableObject {
    @Published var username = ""
    @Published var password = ""
    @Published var isLoading = false
    @Published var errorMessage: String?
    @Published var loggedInUser: String?

    private let api = ApiClient(enginePlatform: HttpClientPlatform())

    func login() async {
        guard username.count >= 3 else {
            errorMessage = "账号至少 3 个字符"
            return
        }
        guard password.count >= 6 else {
            errorMessage = "密码至少 6 位"
            return
        }
        isLoading = true
        errorMessage = nil
        defer { isLoading = false }

        let result = await api.login(username: username, password: password)
        switch result {
        case .success(let auth):
            loggedInUser = auth.user.nickname
        case .failure(let failure):
            errorMessage = failure.message
        }
    }
}
