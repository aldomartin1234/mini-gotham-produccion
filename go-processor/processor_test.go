package main

import (
	"testing"

	"github.com/stretchr/testify/assert"
)

func TestProcesar(t *testing.T) {
	casos := []struct {
		nombre      string
		mensaje     []byte
		esperaError bool
	}{
		{
			nombre:      "json valido",
			mensaje:     []byte(`{"id":1,"tipo":"test","payload":"hola"}`),
			esperaError: false,
		},
		{
			nombre:      "json invalido",
			mensaje:     []byte(`{roto`),
			esperaError: true,
		},
		{
			nombre:      "json vacio",
			mensaje:     []byte(``),
			esperaError: true,
		},
	}

	for _, c := range casos {
		t.Run(c.nombre, func(t *testing.T) {
			err := procesar(c.mensaje)
			if c.esperaError {
				assert.Error(t, err)
			} else {
				assert.NoError(t, err)
			}
		})
	}
}