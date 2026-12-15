// swift-tools-version: 5.9
import PackageDescription

let package = Package(
    name: "MeruguJuniorCollegeIOS",
    platforms: [.iOS(.v17)],
    products: [
        .library(name: "MeruguJuniorCollegeIOS", targets: ["MeruguJuniorCollegeIOS"])
    ],
    targets: [
        .target(
            name: "MeruguJuniorCollegeIOS",
            path: "Sources"
        )
    ]
)
