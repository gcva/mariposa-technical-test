package service

import (
	"errors"
	"testing"

	"github.com/mariposa/go-customer/internal/domain"
)

type mockCustomerRepository struct {
	customer *domain.Customer
	err      error
}

func (m *mockCustomerRepository) FindByID(_ string) (*domain.Customer, error) {
	return m.customer, m.err
}

func TestGetByID_Found(t *testing.T) {
	want := &domain.Customer{ID: "customer-1", Name: "Alice", Email: "alice@example.com", Active: true}
	svc := NewCustomerService(&mockCustomerRepository{customer: want})

	got, err := svc.GetByID("customer-1")

	if err != nil {
		t.Fatalf("expected no error, got %v", err)
	}
	if got.ID != want.ID || got.Name != want.Name {
		t.Errorf("expected %+v, got %+v", want, got)
	}
}

func TestGetByID_NotFound(t *testing.T) {
	svc := NewCustomerService(&mockCustomerRepository{customer: nil})

	_, err := svc.GetByID("customer-99")

	if !errors.Is(err, ErrCustomerNotFound) {
		t.Errorf("expected ErrCustomerNotFound, got %v", err)
	}
}

func TestGetByID_RepositoryError(t *testing.T) {
	repoErr := errors.New("db failure")
	svc := NewCustomerService(&mockCustomerRepository{err: repoErr})

	_, err := svc.GetByID("customer-1")

	if !errors.Is(err, repoErr) {
		t.Errorf("expected repository error, got %v", err)
	}
}
