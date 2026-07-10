/** @type {import('next').NextConfig} */
const apiRewriteTarget = process.env.API_REWRITE_TARGET ?? "http://localhost:8080";

const nextConfig = {
  output: "standalone",
  async rewrites() {
    return [
      {
        source: "/api/:path*",
        destination: `${apiRewriteTarget}/api/:path*`
      }
    ];
  }
};

export default nextConfig;
