function searchAccount() {

    const value = document.getElementById("searchInput").value;

    if(value === "") {
        alert("Please enter a value");
        return;
    }

    fetch("/api/search?value=" + encodeURIComponent(value))
        .then(response => response.json())
        .then(data => {

            let html = "";

            if(data.length === 0){

                html =
                `
                    <h3>No account found</h3>
                `;

            } else {

                data.forEach(account => {

                    html += `
                    <div class="card">

                        <h3>${account.username}</h3>

                        <p>
                            Employee ID :
                            ${account.employeeId}
                        </p>

                        <p>
                            Email :
                            ${account.email}
                        </p>

                    </div>
                    `;
                });
            }

            document.getElementById("resultContainer").innerHTML = html;
        });
}