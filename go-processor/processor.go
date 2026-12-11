package main

import (
	"encoding/json"
	"log"
)

type Evento struct {
	ID      int64  `json:"id"`
	Tipo    string `json:"tipo"`
	Payload string `json:"payload"`
}

func procesar(mensaje []byte) error {
	var evento Evento
	if err := json.Unmarshal(mensaje, &evento); err != nil {
		log.Printf("Error parseando mensaje: %v", err)
		return err
	}

	log.Printf("Evento procesado: id=%d, tipo=%s, payload=%s",
		evento.ID, evento.Tipo, evento.Payload)
	return nil
}