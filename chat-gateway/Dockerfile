# syntax=docker/dockerfile:1
FROM golang:1.22-alpine AS build
WORKDIR /src

# copy and download deps
COPY go.mod ./
RUN go mod download

# copy all source files
COPY . .

# build binary
RUN CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -o /app/go-proxy .

# small runtime image
FROM alpine:3.20
RUN apk add --no-cache tzdata ca-certificates
ENV TZ=Asia/Yangon
WORKDIR /app
COPY --from=build /app/go-proxy /usr/local/bin/go-proxy
ENTRYPOINT ["/usr/local/bin/go-proxy"]