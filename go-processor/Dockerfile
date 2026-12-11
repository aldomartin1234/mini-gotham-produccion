FROM golang:1.22-alpine AS build
WORKDIR /app
COPY go.mod ./
RUN go mod download
COPY . .
RUN go build -o processor .

FROM alpine:3.19
WORKDIR /app
COPY --from=build /app/processor .
EXPOSE 8081
ENTRYPOINT ["./processor"]