import SwiftUI

struct ContentView: View {
    @StateObject private var vm = LoginViewModel()

    var body: some View {
        ZStack {
            LinearGradient(
                colors: [Color(red: 0.98, green: 0.90, blue: 0.92),
                         Color(red: 0.94, green: 0.38, blue: 0.50)],
                startPoint: .top, endPoint: .bottom
            )
            .ignoresSafeArea()

            VStack(spacing: 18) {
                Text("💕")
                    .font(.system(size: 54))
                Text("晚风来信")
                    .font(.title.bold())
                    .foregroundColor(.white)
                Text("遇见对的人，从一句你好开始")
                    .font(.subheadline)
                    .foregroundColor(.white.opacity(0.85))

                VStack(spacing: 12) {
                    TextField("账号", text: $vm.username)
                        .autocapitalization(.none)
                        .padding(14)
                        .background(Color.white.opacity(0.92))
                        .cornerRadius(12)

                    SecureField("密码", text: $vm.password)
                        .padding(14)
                        .background(Color.white.opacity(0.92))
                        .cornerRadius(12)

                    if let err = vm.errorMessage {
                        Text(err)
                            .font(.footnote)
                            .foregroundColor(.white)
                    }

                    Button(action: {
                        Task { await vm.login() }
                    }) {
                        if vm.isLoading {
                            ProgressView().progressViewStyle(.circular)
                        } else {
                            Text("登录")
                                .fontWeight(.semibold)
                                .frame(maxWidth: .infinity)
                        }
                    }
                    .padding(14)
                    .background(Color.white)
                    .foregroundColor(Color(red: 0.88, green: 0.32, blue: 0.46))
                    .cornerRadius(12)
                    .disabled(vm.isLoading)
                }
                .padding(.top, 30)

                if let name = vm.loggedInUser {
                    Text("登录成功，欢迎 \(name)")
                        .font(.headline)
                        .foregroundColor(.white)
                }

                Spacer()
            }
            .padding(.horizontal, 28)
            .padding(.top, 60)
        }
    }
}

@main
struct WanfengApp: View {
    var body: some View {
        ContentView()
    }
}
