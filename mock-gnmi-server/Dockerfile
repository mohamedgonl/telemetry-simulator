FROM golang:1.20-alpine AS builder

WORKDIR /app

COPY go.mod main.go ./
RUN go mod tidy
RUN go build -o mock-gnmi-target main.go

FROM alpine:3.18
WORKDIR /app
COPY --from=builder /app/mock-gnmi-target .

EXPOSE 9339
CMD ["./mock-gnmi-target"]
