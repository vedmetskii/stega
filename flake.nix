{
  inputs = {
    nixpkgs.url = "github:nixos/nixpkgs/nixpkgs-unstable";
    flake-utils.url = "github:numtide/flake-utils";
  };

  outputs =
    { nixpkgs, flake-utils, ... }:
    flake-utils.lib.eachDefaultSystem (
      system:
      let
        system = "x86_64-linux";
        pkgs = import nixpkgs {
          inherit system;
        };
        jfxLibs = with pkgs; [
          libx11
          libxxf86vm
          libxtst
          libxi
          libxrender
          libglvnd
          gtk3
          glib
          cairo
          fontconfig
          freetype
        ];
        fontsConf = pkgs.writeText "fonts.conf" ''
          <?xml version="1.0"?>
          <!DOCTYPE fontconfig SYSTEM "fonts.dtd">
          <fontconfig>
            <dir>/usr/share/fonts</dir>
            <dir>/usr/local/share/fonts</dir>
            <dir>~/.local/share/fonts</dir>
            <cachedir>~/.cache/fontconfig</cachedir>
          </fontconfig>
        '';
      in
      {
        devShells = {
          default = pkgs.mkShell {
            packages = [ pkgs.jdk25 ];
            LD_LIBRARY_PATH = pkgs.lib.makeLibraryPath jfxLibs;
            FONTCONFIG_FILE = "${fontsConf}";
          };
        };
      }
    );
}
