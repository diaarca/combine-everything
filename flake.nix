{
    description = "Development environment for Combine Everything mod";
    inputs.nixpkgs.url = "github:NixOS/nixpkgs/nixos-unstable";
    outputs = { nixpkgs, ... }:
        let
            systems = [
                "aarch64-darwin"
                "x86_64-darwin"
                "aarch64-linux"
                "x86_64-linux"
            ];
        in
        {
            devShells = nixpkgs.lib.genAttrs systems (system:
                let
                    pkgs = nixpkgs.legacyPackages.${system};
                in
                {
                    default = pkgs.mkShell {
                        packages = [
                            pkgs.jdk25
                            pkgs.jdt-language-server
                        ];

                        JAVA_HOME = pkgs.jdk25.home;
                    };
                }
            );
        };
}
