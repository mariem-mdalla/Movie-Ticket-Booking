<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Select seats | CINÉMA</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/site.css?v=cinema-flow-5">
</head>
<body>
    <%@ include file="fragments/header.jspf" %>
    <main class="page-shell seat-page">
        <nav class="breadcrumbs" aria-label="Breadcrumb">
            <a href="${pageContext.request.contextPath}/showtimes">Programme</a>
            <span aria-hidden="true">/</span>
            <span>Select seats</span>
        </nav>

        <section class="seat-screening card" aria-label="Selected screening">
            <div class="seat-screening__title">
                <p class="eyebrow">SELECTED SCREENING</p>
                <h1><c:out value="${seatMap.showtime.movieTitle}" /></h1>
            </div>
            <dl class="screening-details">
                <div><dt>Date</dt><dd><c:out value="${seatMap.showtime.displayDate}" /></dd></div>
                <div><dt>Start – end</dt><dd><c:out value="${seatMap.showtime.displayStartTime}" /> – <c:out value="${seatMap.showtime.displayEndTime}" /></dd></div>
                <div><dt>Room</dt><dd><c:out value="${seatMap.showtime.auditoriumName}" /></dd></div>
                <div><dt>Price / seat</dt><dd><c:out value="${seatMap.showtime.price}" /> TND</dd></div>
            </dl>
            <a class="text-link" href="${pageContext.request.contextPath}/showtimes">Change screening</a>
        </section>

        <c:if test="${not empty param.message}">
            <p id="seat-update-message" class="seat-alert" role="alert"><c:out value="${param.message}" /></p>
        </c:if>
        <c:if test="${empty param.message}">
            <p id="seat-update-message" class="seat-alert" role="alert"></p>
        </c:if>

        <form id="booking-form" class="seat-layout" method="post" action="${pageContext.request.contextPath}/book"
              data-price="${seatMap.showtime.price}"
              data-restored-seat-ids="${restoredSeatIds}"
              data-status-url="${pageContext.request.contextPath}/showtimes/seats/status?id=${seatMap.showtime.id}">
            <input type="hidden" name="showtimeId" value="${seatMap.showtime.id}">
            <input type="hidden" name="_csrf" value="${csrfToken}">

            <section class="seat-map-panel card" aria-label="Choose seats">
                <p class="screen-bar">Screen</p>
                <p class="seat-map-instruction">Choose up to 6 seats. Gray seats are already taken.</p>
                <div class="seat-map-grid">
                    <c:forEach var="row" items="${seatMap.rows}">
                        <section class="seat-row" aria-label="Row ${row.label}">
                            <span class="row-label"><c:out value="${row.label}" /></span>
                            <c:forEach var="seat" items="${row.seats}">
                                <label class="seat ${seat.taken ? 'taken' : 'free'}">
                                    <input type="checkbox" name="seatIds" value="${seat.id}"
                                           data-label="${row.label}${seat.seatNumber}"
                                           <c:if test="${seat.taken}">disabled</c:if>>
                                    <span><c:out value="${row.label}${seat.seatNumber}" /></span>
                                </label>
                            </c:forEach>
                        </section>
                    </c:forEach>
                </div>
                <div class="seat-legend" aria-label="Seat key">
                    <span><i class="legend-swatch legend-free"></i>Free</span>
                    <span><i class="legend-swatch legend-selected"></i>Selected</span>
                    <span><i class="legend-swatch legend-taken"></i>Taken</span>
                </div>
            </section>

            <aside id="booking-summary" class="booking-summary card" aria-live="polite">
                <p class="eyebrow">BOOKING SUMMARY</p>
                <h2>Your seats</h2>
                <c:if test="${sessionScope.authRole eq 'ADMIN'}">
                    <div class="form-field admin-customer-picker">
                        <label for="customerId">Book for customer</label>
                        <select id="customerId" name="customerId" required>
                            <option value="">Choose a customer account</option>
                            <option value="walk-in">Walk-in customer · no account</option>
                            <c:forEach var="customer" items="${bookingCustomers}">
                                <option value="${customer.id}"><c:out value="${customer.username}" /></option>
                            </c:forEach>
                        </select>
                        <span class="form-hint">Account bookings appear in the customer’s reservations. Walk-in bookings stay under the admin account for staff lookup.</span>
                    </div>
                </c:if>
                <p id="selected-seats" class="summary-seats">None</p>
                <div class="summary-total"><span>Total</span><strong><span id="booking-total">0.00</span> TND</strong></div>
                <button id="confirm-booking" class="button--wide" type="submit" disabled>Confirm reservation</button>
                <p class="summary-note">Select at least one seat to continue.</p>
            </aside>
        </form>

        <noscript><p class="notice-message">JavaScript is off. You can still select seats and submit; the server will check your selection.</p></noscript>
    </main>
    <%@ include file="fragments/footer.jspf" %>
    <script src="${pageContext.request.contextPath}/seat-map.js?v=seat-flow-2" defer></script>
</body>
</html>
