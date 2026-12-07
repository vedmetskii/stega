{
  description = "JavaFX App";

  inputs = {
    nixpkgs.url = "github:nixos/nixpkgs/nixpkgs-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs =
    {
      nixpkgs,
      flake-utils,
      ...
    }:
    flake-utils.lib.eachDefaultSystem (
      system:
      let
        pkgs = import nixpkgs { inherit system; };
      in
      {
        devShells = {
          default = pkgs.mkShell {
            packages = with pkgs; [
              just
              javaPackages.compiler.temurin-bin.jdk-26
              gradle_9
            ];
          };
        };
        packages = {
          default = pkgs.stdenv.mkDerivation {
            pname = "stega";
            version = "0.1.0";

            src = ./.;

            nativeBuildInputs = with pkgs; [
              javaPackages.compiler.temurin-bin.jdk-26
              gradle_9
              stripJavaArchivesHook
            ];

            buildPhase = ''
              runHook preBuild
              gradle jar
              runHook postBuild
            '';

            installPhase = ''
              runHook preInstall
              install -Dm644 build/libs/stega.jar $out/share/java/stega.jar
              runHook postInstall
            '';
          };
        };
      }
    );

}
