/**
 */
package Statechart;


/**
 * <!-- begin-user-doc -->
 * A representation of the model object '<em><b>State</b></em>'.
 * <!-- end-user-doc -->
 *
 * <p>
 * The following features are supported:
 * </p>
 * <ul>
 *   <li>{@link Statechart.State#getEntryAction <em>Entry Action</em>}</li>
 *   <li>{@link Statechart.State#getExitAction <em>Exit Action</em>}</li>
 * </ul>
 *
 * @see Statechart.StatechartPackage#getState()
 * @model abstract="true"
 * @generated
 */
public interface State extends Vertex {
	/**
	 * Returns the value of the '<em><b>Entry Action</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Entry Action</em>' attribute.
	 * @see #setEntryAction(String)
	 * @see Statechart.StatechartPackage#getState_EntryAction()
	 * @model
	 * @generated
	 */
	String getEntryAction();

	/**
	 * Sets the value of the '{@link Statechart.State#getEntryAction <em>Entry Action</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Entry Action</em>' attribute.
	 * @see #getEntryAction()
	 * @generated
	 */
	void setEntryAction(String value);

	/**
	 * Returns the value of the '<em><b>Exit Action</b></em>' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @return the value of the '<em>Exit Action</em>' attribute.
	 * @see #setExitAction(String)
	 * @see Statechart.StatechartPackage#getState_ExitAction()
	 * @model
	 * @generated
	 */
	String getExitAction();

	/**
	 * Sets the value of the '{@link Statechart.State#getExitAction <em>Exit Action</em>}' attribute.
	 * <!-- begin-user-doc -->
	 * <!-- end-user-doc -->
	 * @param value the new value of the '<em>Exit Action</em>' attribute.
	 * @see #getExitAction()
	 * @generated
	 */
	void setExitAction(String value);

} // State
