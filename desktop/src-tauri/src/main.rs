#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

use serde::Serialize;

#[derive(Serialize)]
struct ServerProfile {
    code: &'static str,
    label: &'static str,
    api_url: &'static str,
}

#[tauri::command]
fn get_server_profiles() -> Vec<ServerProfile> {
    vec![
        ServerProfile {
            code: "AWS_CLOUD",
            label: "AWS Cloud (Production ALB)",
            api_url: "https://api.college-erp.merugu.edu.in",
        },
        ServerProfile {
            code: "ON_PREM",
            label: "College On-Premises LAN Server",
            api_url: "http://192.168.1.50:8080",
        },
    ]
}

fn main() {
    tauri::Builder::default()
        .invoke_handler(tauri::generate_handler![get_server_profiles])
        .run(tauri::generate_context!())
        .expect("error while running Merugu Junior College ERP Desktop");
}
