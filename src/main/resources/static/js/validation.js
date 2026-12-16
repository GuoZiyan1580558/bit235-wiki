/*
 * Client-side (JavaScript) validation for the BIT235 Wiki.
 *
 * Why: the brief asks for at least one HTML validation technique AND at least
 * one JavaScript validation technique, so invalid input is stopped in the
 * browser before it ever reaches the server (fewer server calls).
 *
 * HTML validation  -> required / minlength / maxlength attributes in the forms
 * JavaScript       -> the checks below plus the confirmation dialogs
 */

/**
 * Validates the create/edit article form and asks for confirmation before saving.
 * @returns {boolean} false stops the form from being submitted.
 */
function validateArticleForm(form) {
    var title = form.title.value.trim();
    var content = form.content.value.trim();
    var categoryId = form.categoryId.value;

    if (title.length < 3) {
        alert("Please enter a title with at least 3 characters.");
        form.title.focus();
        return false;
    }
    if (title.length > 150) {
        alert("The title cannot be longer than 150 characters.");
        form.title.focus();
        return false;
    }
    if (categoryId === "") {
        alert("Please choose a category for this article.");
        form.categoryId.focus();
        return false;
    }
    if (content.length < 20) {
        alert("Please write at least 20 characters of content.");
        form.content.focus();
        return false;
    }

    // "Ask for confirmation to save changes" - required by the brief.
    return confirm("Save changes to this article?");
}

/**
 * Validates the create-category form.
 */
function validateCategoryForm(form) {
    var name = form.name.value.trim();

    if (name.length < 2) {
        alert("Please enter a category name with at least 2 characters.");
        form.name.focus();
        return false;
    }
    if (name.length > 80) {
        alert("The category name cannot be longer than 80 characters.");
        form.name.focus();
        return false;
    }
    return confirm("Save this new category?");
}

/**
 * Simple client-side check for the login form.
 */
function validateLoginForm(form) {
    var username = form.username.value.trim();
    var password = form.password.value;

    if (username === "" || password === "") {
        alert("Please enter both a username and a password.");
        return false;
    }
    return true;
}

/**
 * Checks the registration form: all fields filled and both passwords equal.
 * (The server checks the passwords again - never trust the browser alone.)
 */
function validateRegisterForm(form) {
    var username = form.username.value.trim();
    var password = form.password.value;
    var confirmPassword = form.confirmPassword.value;

    if (username.length < 2) {
        alert("Please choose a username with at least 2 characters.");
        form.username.focus();
        return false;
    }
    if (password === "") {
        alert("Please choose a password.");
        form.password.focus();
        return false;
    }
    if (password !== confirmPassword) {
        alert("The two passwords do not match.");
        form.confirmPassword.focus();
        return false;
    }
    return true;
}

/**
 * Confirmation dialog used before deleting a record.
 * @param {string} label what is about to be deleted, e.g. "this article"
 */
function confirmDelete(label) {
    return confirm("Are you sure you want to delete " + label + "? This action cannot be undone.");
}

/**
 * Checks the "change my password" form before it is sent.
 * The server repeats every check, including the current password.
 */
function validatePasswordChange(form) {
    var currentPassword = form.currentPassword.value;
    var newPassword = form.newPassword.value;
    var confirmPassword = form.confirmPassword.value;

    if (currentPassword === "") {
        alert("Please enter your current password.");
        form.currentPassword.focus();
        return false;
    }
    if (newPassword.length < 3) {
        alert("The new password must be at least 3 characters long.");
        form.newPassword.focus();
        return false;
    }
    if (newPassword !== confirmPassword) {
        alert("The two new passwords do not match.");
        form.confirmPassword.focus();
        return false;
    }
    if (newPassword === currentPassword) {
        alert("The new password must be different from the current one.");
        form.newPassword.focus();
        return false;
    }
    return true;
}