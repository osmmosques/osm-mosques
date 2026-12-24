# Packages the standalone server built by Maven; see ../build-images.sh.
ARG BASE_IMAGE=node:26-alpine
FROM ${BASE_IMAGE}
WORKDIR /app
COPY .next/standalone ./
COPY .next/static ./.next/static
COPY public ./public
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 HOSTNAME=0.0.0.0 PORT=3000
USER node
CMD ["node", "server.js"]
