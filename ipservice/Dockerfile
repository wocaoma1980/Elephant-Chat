FROM golang:1.23-alpine AS build
WORKDIR /src
COPY go.mod go.sum ./
RUN go mod download
COPY . .
RUN CGO_ENABLED=0 GOOS=linux GOARCH=amd64 go build -o ipservice .

FROM alpine:3.20
RUN apk add --no-cache --virtual .run-deps ca-certificates && update-ca-certificates || true
WORKDIR /app
COPY --from=build /src/ipservice /usr/local/bin/ipservice
EXPOSE 4545
ENTRYPOINT ["/usr/local/bin/ipservice"]
