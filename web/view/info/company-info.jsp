<form action="${pageContext.request.contextPath}/company-register"
      method="post">

    <input type="text"
           name="companyName"
           placeholder="Company Name"
           required>

    <input type="text"
           name="taxCode"
           placeholder="Tax Code"
           required>

    <input type="text"
           name="companySize"
           placeholder="Company Size">

    <input type="text"
           name="address"
           placeholder="Address"
           required>

    <input type="email"
           name="email"
           placeholder="Company Email"
           required>

    <input type="text"
           name="phoneNumber"
           placeholder="Phone Number">

    <input type="text"
           name="websiteUrl"
           placeholder="Website">

    <textarea name="description"
              placeholder="Description"></textarea>

    <button type="submit">
        Submit Company
    </button>

</form>