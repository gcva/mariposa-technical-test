package handler

import (
	"encoding/json"
	"errors"
	"net/http"
	"net/http/httptest"
	"testing"

	"github.com/gin-gonic/gin"
	"github.com/mariposa/go-customer/internal/domain"
	"github.com/mariposa/go-customer/internal/service"
)

type mockCustomerService struct {
	customer *domain.Customer
	err      error
}

func (m *mockCustomerService) GetByID(_ string) (*domain.Customer, error) {
	return m.customer, m.err
}

func setupRouter(svc service.CustomerService) *gin.Engine {
	gin.SetMode(gin.TestMode)
	r := gin.New()
	NewCustomerHandler(svc).RegisterRoutes(r)
	return r
}

func TestGetCustomer_OK(t *testing.T) {
	customer := &domain.Customer{ID: "customer-1", Name: "Alice", Email: "alice@example.com", Active: true}
	r := setupRouter(&mockCustomerService{customer: customer})

	w := httptest.NewRecorder()
	r.ServeHTTP(w, httptest.NewRequest(http.MethodGet, "/customers/customer-1", nil))

	if w.Code != http.StatusOK {
		t.Fatalf("expected 200, got %d", w.Code)
	}

	var got domain.Customer
	if err := json.Unmarshal(w.Body.Bytes(), &got); err != nil {
		t.Fatalf("failed to decode response: %v", err)
	}
	if got.ID != customer.ID || got.Name != customer.Name {
		t.Errorf("unexpected response body: %+v", got)
	}
}

func TestGetCustomer_NotFound(t *testing.T) {
	r := setupRouter(&mockCustomerService{err: service.ErrCustomerNotFound})

	w := httptest.NewRecorder()
	r.ServeHTTP(w, httptest.NewRequest(http.MethodGet, "/customers/customer-99", nil))

	if w.Code != http.StatusNotFound {
		t.Fatalf("expected 404, got %d", w.Code)
	}
}

func TestGetCustomer_InternalError(t *testing.T) {
	r := setupRouter(&mockCustomerService{err: errors.New("unexpected failure")})

	w := httptest.NewRecorder()
	r.ServeHTTP(w, httptest.NewRequest(http.MethodGet, "/customers/customer-1", nil))

	if w.Code != http.StatusInternalServerError {
		t.Fatalf("expected 500, got %d", w.Code)
	}
}
