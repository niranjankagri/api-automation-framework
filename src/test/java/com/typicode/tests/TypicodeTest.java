package com.typicode.tests;

import java.util.List;

import org.json.JSONObject;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import com.typicode.manager.Manager;
import com.typicode.response.Comment;
import com.typicode.response.Post;
import com.typicode.response.User;
import com.typicode.testdata.BaseTest;
import com.typicode.utils.Util;

import io.qameta.allure.Description;

/**
 * API tests for JSONPlaceholder (https://jsonplaceholder.typicode.com): users, posts and comments.
 * The username comes from src/resources/data.properties.
 */
public class TypicodeTest extends BaseTest {
	
	/**
	 * GET /users returns at least one user
	 */
	@Test (description="[TC-201] Validating get all users endpoint")
	@Description("Test Description: Validating get all users endpoint")
	public void tc201_validateGetAllUsersEndpoint() {
		List<User> usersList = Manager.getUserManager().getAllUsers();
		Assert.assertNotEquals(usersList.size(), 0);
	}
	
	/**
	 * GET /users?username= finds the user from data.properties, with every field filled
	 */
	@Test (description="[TC-202] Validating get user by username endpoint")
	@Description("Test Description: Validating get user by username endpoint")
	public void tc202_validateGetUserByUsernameEndpoint() {
		User user = Manager.getUserManager().getUserByUserName(getUsername());
		Assert.assertEquals(user.getUsername(), getUsername());
		Assert.assertNotNull(user.getId());
		Assert.assertNotNull(user.getName());
		Assert.assertNotNull(user.getEmail());
		Assert.assertNotNull(user.getAddress());
		Assert.assertNotNull(user.getPhone());
		Assert.assertNotNull(user.getWebsite());
		Assert.assertNotNull(user.getCompany());
	}
	
	/**
	 * GET /posts returns at least one post
	 */
	@Test (description="[TC-203] Validating get all posts endpoint")
	@Description("Test Description: Validating get all posts endpoint")
	public void tc203_validateGetAllPostsEndpoint() {
		List<Post> postsList = Manager.getPostManager().getAllPosts();
		Assert.assertNotEquals(postsList.size(), 0);
	}
	
	/**
	 * GET /posts?userId= returns the posts of the searched user
	 */
	@Test (description="[TC-204] Validating get all posts of user by userid endpoint")
	@Description("Test Description: Validating get all posts of user by userid endpoint")
	public void tc204_validateGetAllPostsOfUserByUserIdEndpoint() {
		User user = Manager.getUserManager().getUserByUserName(getUsername());
		List<Post> userPosts = Manager.getPostManager().getAllPostsOfUserByUserId(user.getId());
		Assert.assertNotEquals(userPosts.size(), 0);
	}
	
	/**
	 * GET /comments returns at least one comment
	 */
	@Test (description="[TC-205] Validating get all comments endpoint")
	@Description("Test Description: Validating get all comments endpoint")
	public void tc205_validateGetAllCommentsEndpoint() {
		List<Comment> commentsOnPosts = Manager.getCommentManager().getAllComments();
		Assert.assertNotEquals(commentsOnPosts.size(), 0);
	}
	
	/**
	 * GET /comments?postId= returns comments for the posts of the searched user
	 */
	@Test (description="[TC-206] Validating get all comments on post by postid endpoint")
	@Description("Test Description: Validating get all comments on post by postid endpoint")
	public void tc206_validateGetAllCommentsOnPostByPostIdEndpoint() {
		User user = Manager.getUserManager().getUserByUserName(getUsername());
		List<Post> userPosts = Manager.getPostManager().getAllPostsOfUserByUserId(user.getId());
		List<Comment> commentsOnPosts = Manager.getCommentManager().getAllCommentsOnPostsByPostId(userPosts);
		Assert.assertNotEquals(commentsOnPosts.size(), 0);
	}

	/**
	 * Main scenario: user by username -> their posts -> all comments on those posts;
	 * every comment email must be valid (soft asserts, so all invalid emails are reported)
	 */
	@Test (description="[TC-207] Validating emails in the comment section are in the proper format")
	@Description("Test Description: Validating emails in the comment section are in the proper format")
	public void tc207_validateEmailFormatOnComments() {
		SoftAssert softAssert = new SoftAssert();
		
		User user = Manager.getUserManager().getUserByUserName(getUsername());
		List<Post> userPosts = Manager.getPostManager().getAllPostsOfUserByUserId(user.getId());
		List<Comment> commentsOnPosts = Manager.getCommentManager().getAllCommentsOnPostsByPostId(userPosts);
		Manager.getCommentManager().validateEmailInAllComments(softAssert, commentsOnPosts);
		
		softAssert.assertAll();
	}
	
	/**
	 * POST /posts creates a post with random title and body; the response contains the new id
	 * and the values that were sent (they are missing when the server did not read the body)
	 */
	@Test (description="[TC-208] Validating create post endpoint")
	@Description("Test Description: Validating create post endpoint")
	public void tc208_validateCreatePostEndpoint() {
		User user = Manager.getUserManager().getUserByUserName(getUsername());
		
		// Request body for the new post
		String postTitle = Util.getRandomWord();
		String postBody = Util.getRandomWord();
		JSONObject post = new JSONObject();
		post.put("userId", user.getId());
		post.put("title", postTitle);
		post.put("body", postBody);
		
		String responseBody = Manager.getPostManager().createPost(post.toString());
		
		// The created post comes back with an id and with the values that were sent
		JSONObject createdPost = new JSONObject(responseBody);
		Assert.assertNotNull(createdPost.get("id"));
		Assert.assertEquals(createdPost.optInt("userId"), user.getId());
		Assert.assertEquals(createdPost.optString("title"), postTitle);
		Assert.assertEquals(createdPost.optString("body"), postBody);
	}
	
	/**
	 * PUT /posts/1 replaces post 1 with a new random title and body; the response is the whole new post
	 */
	@Test (description="[TC-209] Validating update post by put method")
	@Description("Test Description: Validating update post by put method")
	public void tc209_validateUpdatePostbyPutMethod() {
		String postTitle = Util.getRandomWord();
		String postBody = Util.getRandomWord();
		
		// Read post 1 and change its title and body
		Post post = Manager.getPostManager().getPostByPostId(1);
		post.setTitle(postTitle);
		post.setBody(postBody);
		
		// new JSONObject(post) reads the getters of Post, so the whole post is sent as JSON
		Post updatedPost = Manager.getPostManager().updatePostByPut(new JSONObject(post).toString(), 1);
		
		Assert.assertEquals(updatedPost.getId(), 1);
		Assert.assertEquals(updatedPost.getUserId(), post.getUserId());
		Assert.assertEquals(updatedPost.getTitle(), postTitle);
		Assert.assertEquals(updatedPost.getBody(), postBody);
	}
	
	/**
	 * PATCH /posts/1 changes only the title and body of post 1; the user stays the same
	 */
	@Test (description="[TC-210] Validating update post by patch method")
	@Description("Test Description: Validating update post by patch method")
	public void tc210_validateUpdatePostbyPatchMethod() {
		String postTitle = Util.getRandomWord();
		String postBody = Util.getRandomWord();
		
		int userId = Manager.getPostManager().getPostByPostId(1).getUserId();
		
		// Only the fields to change
		JSONObject body = new JSONObject();
		body.put("title", postTitle);
		body.put("body", postBody);
		
		Post post = Manager.getPostManager().updatePostByPatch(body.toString(), 1);
		
		Assert.assertEquals(post.getId(), 1);
		Assert.assertEquals(post.getUserId(), userId);
		Assert.assertEquals(post.getTitle(), postTitle);
		Assert.assertEquals(post.getBody(), postBody);
	}
	
	/**
	 * DELETE /posts/1 returns 200 (the status check is in PostManager)
	 */
	@Test (description="[TC-211] Validating delete post endpoint")
	@Description("Test Description: Validating delete post endpoint")
	public void tc211_validateDeletePostEndpoint() {
		
		Manager.getPostManager().deletePostOfUser(1);
		
	}
	
	/**
	 * Demo test that always passes, to show the passed layout in the reports
	 */
	@Test (description="Checking pass test layout", groups = "demo")
	@Description("Test Description: Pass test layout")
	public void passTest(){
		Assert.assertTrue(true);
	}
	
	/**
	 * Demo test that always fails, to show the failed layout in the reports
	 */
	@Test (description="Checking fail test layout", groups = "demo")
	@Description("Test Description: Fail test layout")
	public void failTest(){
		Assert.assertTrue(false);
	}
	
	/**
	 * Demo test that is always skipped, to show the skipped layout in the reports
	 */
	@Test (description="Checking skip test layout", groups = "demo")
	@Description("Test Description: Skip test layout")
	public void skipTest(){
		throw new SkipException("Skipping - This is not ready for testing ");
	}
}
