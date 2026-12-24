import type { NextConfig } from "next";

const config: NextConfig = {
  output: "standalone",
  // Development only: in a deployment the ingress routes /api to the backend.
  async rewrites() {
    const backend = process.env.BACKEND_URL;
    return backend ? [{ source: "/api/:path*", destination: `${backend}/api/:path*` }] : [];
  },
};

export default config;
