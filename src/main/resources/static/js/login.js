
document.addEventListener("DOMContentLoaded", function() {

    // ELEMENTS
    const emailInput = document.getElementById("email");
    const passwordInput = document.getElementById("password");
    const lock = document.getElementById("lockCharacter");
    const door = document.getElementById("vaultDoor");
    const doorCaption = document.getElementById("doorCaption");
    const loginForm = document.getElementById("loginForm");
    const mascotKey = document.getElementById("mascotKey");

    if (!emailInput || !passwordInput || !lock || !door || !loginForm) {
        return;
    }

    // AUTHENTICATION STATES
    const isLoginError =
        document.body.classList.contains("login-error");

    const isLoginSuccess =
        document.body.classList.contains("login-success");

    let movementTimer = null;
    let currentProgress = 0;

    // WALKING DISTANCE
    function getWalkingDistance() {

        const lockRect = lock.getBoundingClientRect();
        const doorRect = door.getBoundingClientRect();

        return Math.max(0, doorRect.left - lockRect.right - 15);
    }

    // MOVE LOCK
    function moveLock(progress) {

        progress = Math.max(0, Math.min(1, progress));
        currentProgress = progress;

        const distance = getWalkingDistance();

        lock.style.setProperty(
            "--walk-distance",
            (distance * progress) + "px"
        );

        if (progress > 0) {
            lock.classList.add("lock-walking");
        } else {
            lock.classList.remove("lock-walking");
        }

        clearTimeout(movementTimer);

        movementTimer = setTimeout(function() {
            lock.classList.remove("lock-walking");
        }, 1900);
    }

    // CALCULATE INPUT PROGRESS
    function calculateProgress() {

        const email = emailInput.value.trim();
        const password = passwordInput.value;

        const emailProgress =
            Math.min(email.length / 25, 1) * 0.45;

        const passwordProgress =
            Math.min(password.length / 12, 1) * 0.55;

        return emailProgress + passwordProgress;
    }

    // HANDLE TYPING
    function handleTyping() {

        if (isLoginError || isLoginSuccess) {
            return;
        }

        const progress = calculateProgress();

        moveLock(progress);

        if (doorCaption) {

            if (progress === 0) {
                doorCaption.textContent = "Your vault awaits...";
            } else if (progress < 0.45) {
                doorCaption.textContent = "Someone is approaching...";
            } else if (progress < 1) {
                doorCaption.textContent = "Almost there...";
            } else {
                doorCaption.textContent = "Ready to enter?";
            }
        }

        lock.classList.remove("lock-sad");
    }

    // EMAIL EVENTS
    emailInput.addEventListener("input", handleTyping);

    emailInput.addEventListener("focus", function() {
        lock.classList.add("lock-looking");
    });

    emailInput.addEventListener("blur", function() {
        lock.classList.remove("lock-looking");
    });

    // PASSWORD EVENTS
    passwordInput.addEventListener("input", handleTyping);

    passwordInput.addEventListener("focus", function() {
        lock.classList.add("lock-curious");
    });

    passwordInput.addEventListener("blur", function() {
        lock.classList.remove("lock-curious");
    });

    // FAILED LOGIN
    function showLoginError() {

        lock.classList.add("lock-sad");
        lock.classList.remove("lock-happy", "lock-walking");

        lock.style.setProperty("--walk-distance", "0px");

        door.classList.remove("door-open");

        if (mascotKey) {
            mascotKey.classList.remove("key-turning");
        }

        if (doorCaption) {
            doorCaption.textContent =
                "Oops! Not quite right. Try again.";
        }
    }

    // SUCCESSFUL LOGIN ANIMATION
    function playSuccessfulLogin() {

        loginForm.querySelectorAll("input, button").forEach(function(element) {
            element.disabled = true;
        });

        lock.classList.remove("lock-sad");
        lock.classList.add("lock-happy");

        if (doorCaption) {
            doorCaption.textContent =
                "Welcome! Your vault is opening...";
        }

        // STEP 1: TURN THE KEY
        setTimeout(function() {

            if (mascotKey) {
                mascotKey.classList.add("key-turning");
            }

            if (doorCaption) {
                doorCaption.textContent = "Unlocking your vault...";
            }

        }, 350);

        // STEP 2: OPEN THE DOOR
        setTimeout(function() {

            door.classList.add("door-open");

            const doorFrame = document.querySelector(".door-frame");

            if (doorFrame) {
                doorFrame.classList.add("vault-revealed");
            }
            if (doorCaption) {
                doorCaption.textContent = "Your vault is open!";
            }

        }, 1050);

        // STEP 3: WALK INSIDE
        setTimeout(function() {

            const lockRect = lock.getBoundingClientRect();
            const doorRect = door.getBoundingClientRect();

            const currentDistance =
                parseFloat(
                    lock.style.getPropertyValue("--walk-distance")
                ) || 0;

            const targetX = doorRect.left + doorRect.width * 0.55;

            const additionalDistance = targetX - lockRect.left;

            const finalDistance = currentDistance + additionalDistance;

            lock.classList.add("lock-walking");

            lock.style.setProperty(
                "--walk-distance",
                finalDistance + "px"
            );

            if (doorCaption) {
                doorCaption.textContent =
                    "Come on in! Your thoughts are safe here.";
            }

        }, 1650);

        // STEP 4: DISAPPEAR INSIDE
        setTimeout(function() {

            lock.classList.remove("lock-walking");
            lock.classList.add("lock-entered");

        }, 3150);

        // STEP 5: GO TO DASHBOARD
        setTimeout(function() {
            window.location.href = "/dashboard";
        }, 3750);
    }

    // SERVER AUTHENTICATION RESULT
    if (isLoginError) {

        showLoginError();

    } else if (isLoginSuccess) {

        playSuccessfulLogin();

    } else {

        moveLock(0);
    }

    // FORM SUBMISSION
    loginForm.addEventListener("submit", function() {

        if (doorCaption) {
            doorCaption.textContent =
                "Checking your credentials...";
        }

        // Spring Security validates credentials.
        // Never open the door merely on button click.
    });

    // RESPONSIVE MOVEMENT
    window.addEventListener("resize", function() {

        if (!isLoginError && !isLoginSuccess) {
            moveLock(currentProgress);
        }
    });

});
