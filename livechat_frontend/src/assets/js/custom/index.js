
$( document ).ready(function() {

    // for popup modal
    $("#popup_modal").modal("show");  


    // for login_register
    $("#form-show-btn1, #form-show-btn2").click(function () {
        $("#form").show();
    })
    $(".close-btn > .btn-close").click(function () {
        $("#form").hide();
    })
    $(".register-tab").click(function () {
        $(".register-box").show();
        $(".login-box").hide();
        $(".register-tab").addClass("active");
        $(".login-tab").removeClass("active");
    });
    $(".login-tab").click(function () {
        $(".login-box").show();
        $(".register-box").hide();
        $(".login-tab").addClass("active");
        $(".register-tab").removeClass("active");
    });
}); 

$(document).on('click', function(event) {
    if (!$(event.target).closest('#form-show-btn1,#form-show-btn2,#form').length) {
        $("#form").hide();
    }
});


// navlink
$('.nav-link').on('click', function() {
    $('.active-link').removeClass('active-link');
    $(this).addClass('active-link');
});



// Scroll to top
var btn = $('#back-to-top');

$(window).scroll(function() {
if ($(window).scrollTop() > 300) {
    btn.addClass('show');
} else {
    btn.removeClass('show');
}
});

btn.on('click', function(e) {
e.preventDefault();
$('html, body').animate({scrollTop:0}, 100);
});

