package main

import (
	"context"
	"fmt"
	"log"
	"net"
	"time"
	"math/rand"

	"github.com/openconfig/gnmi/proto/gnmi"
	"google.golang.org/grpc"
	"google.golang.org/grpc/reflection"
)

type server struct {
	gnmi.UnimplementedGNMIServer
}

func (s *server) Capabilities(ctx context.Context, req *gnmi.CapabilityRequest) (*gnmi.CapabilityResponse, error) {
	return &gnmi.CapabilityResponse{
		GNMIVersion: "0.8.0",
		SupportedModels: []*gnmi.ModelData{
			{Name: "openconfig-interfaces", Organization: "OpenConfig", Version: "2.4.1"},
		},
		SupportedEncodings: []gnmi.Encoding{gnmi.Encoding_JSON},
	}, nil
}

func (s *server) Get(ctx context.Context, req *gnmi.GetRequest) (*gnmi.GetResponse, error) {
	return &gnmi.GetResponse{}, nil
}

func (s *server) Subscribe(stream gnmi.GNMI_SubscribeServer) error {
	req, err := stream.Recv()
	if err != nil {
		return err
	}
	log.Printf("Received subscribe request: %v", req)

	// Send Sync Response
	err = stream.Send(&gnmi.SubscribeResponse{
		Response: &gnmi.SubscribeResponse_SyncResponse{SyncResponse: true},
	})
	if err != nil {
		return err
	}

	ticker := time.NewTicker(5 * time.Second)
	defer ticker.Stop()

	// Infinite loop to send dummy data updates
	for {
		select {
		case <-stream.Context().Done():
			log.Println("Client disconnected")
			return nil
		case <-ticker.C:
			val := rand.Float64() * 100
			jsonBytes := []byte(fmt.Sprintf(`{"device_brand": "cisco_ios", "metric": "memory_usage", "value": %.2f}`, val))

			update := &gnmi.Update{
				Path: &gnmi.Path{
					Elem: []*gnmi.PathElem{
						{Name: "interfaces"},
						{Name: "interface", Key: map[string]string{"name": "eth0"}},
						{Name: "state"},
						{Name: "counters"},
					},
				},
				Val: &gnmi.TypedValue{
					Value: &gnmi.TypedValue_JsonVal{JsonVal: jsonBytes},
				},
			}

			notif := &gnmi.Notification{
				Timestamp: time.Now().UnixNano(),
				Prefix:    &gnmi.Path{},
				Update:    []*gnmi.Update{update},
			}

			res := &gnmi.SubscribeResponse{
				Response: &gnmi.SubscribeResponse_Update{Update: notif},
			}

			if err := stream.Send(res); err != nil {
				log.Printf("Error sending update: %v", err)
				return err
			}
			log.Printf("Sent update value: %.2f", val)
		}
	}
}

func main() {
	lis, err := net.Listen("tcp", ":9339")
	if err != nil {
		log.Fatalf("failed to listen: %v", err)
	}
	s := grpc.NewServer()
	gnmi.RegisterGNMIServer(s, &server{})
	reflection.Register(s)

	log.Println("Mock gNMI server listening on :9339")
	if err := s.Serve(lis); err != nil {
		log.Fatalf("failed to serve: %v", err)
	}
}
