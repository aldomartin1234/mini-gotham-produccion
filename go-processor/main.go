package main

import (
	"context"
	"log"
	"net/http"
	"os"

	"github.com/segmentio/kafka-go"
)

func main() {
	brokers := getEnv("KAFKA_BROKERS", "kafka:9092")
	topic := getEnv("KAFKA_TOPIC", "eventos")
	group := getEnv("KAFKA_GROUP", "go-processor")
	port := getEnv("PORT", "8081")

	http.HandleFunc("/health", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		w.WriteHeader(http.StatusOK)
		w.Write([]byte(`{"status":"ok","service":"go-processor"}`))
	})

	go func() {
		log.Printf("Health check en :%s/health", port)
		if err := http.ListenAndServe(":"+port, nil); err != nil {
			log.Fatalf("Error en el servidor HTTP: %v", err)
		}
	}()

	reader := kafka.NewReader(kafka.ReaderConfig{
		Brokers:     []string{brokers},
		Topic:       topic,
		GroupID:     group,
		StartOffset: kafka.FirstOffset,
		MinBytes:    10,
		MaxBytes:    10e6,
	})
	defer reader.Close()

	log.Printf("Consumiendo de Kafka (topic=%s, group=%s)", topic, group)

	ctx := context.Background()
	for {
		mensaje, err := reader.ReadMessage(ctx)
		if err != nil {
			log.Printf("Error leyendo mensaje: %v", err)
			continue
		}
		log.Printf("Mensaje recibido: key=%s, value=%s", string(mensaje.Key), string(mensaje.Value))
		if err := procesar(mensaje.Value); err != nil {
			log.Printf("Error procesando mensaje: %v", err)
		}
	}
}

func getEnv(key, defaultValue string) string {
	if value, ok := os.LookupEnv(key); ok {
		return value
	}
	return defaultValue
}