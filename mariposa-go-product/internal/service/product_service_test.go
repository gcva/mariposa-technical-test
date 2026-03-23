package service

import (
	"errors"
	"testing"

	"github.com/mariposa/go-product/internal/domain"
)

type mockProductRepository struct {
	product *domain.Product
	err     error
}

func (m *mockProductRepository) FindByID(_ string) (*domain.Product, error) {
	return m.product, m.err
}

func TestGetByID_Found(t *testing.T) {
	want := &domain.Product{ID: "product-1", Name: "Laptop Pro", Description: "High-performance laptop", Price: 1299.99}
	svc := NewProductService(&mockProductRepository{product: want})

	got, err := svc.GetByID("product-1")

	if err != nil {
		t.Fatalf("expected no error, got %v", err)
	}
	if got.ID != want.ID || got.Name != want.Name || got.Price != want.Price {
		t.Errorf("expected %+v, got %+v", want, got)
	}
}

func TestGetByID_NotFound(t *testing.T) {
	svc := NewProductService(&mockProductRepository{product: nil})

	_, err := svc.GetByID("product-99")

	if !errors.Is(err, ErrProductNotFound) {
		t.Errorf("expected ErrProductNotFound, got %v", err)
	}
}

func TestGetByID_RepositoryError(t *testing.T) {
	repoErr := errors.New("db failure")
	svc := NewProductService(&mockProductRepository{err: repoErr})

	_, err := svc.GetByID("product-1")

	if !errors.Is(err, repoErr) {
		t.Errorf("expected repository error, got %v", err)
	}
}
